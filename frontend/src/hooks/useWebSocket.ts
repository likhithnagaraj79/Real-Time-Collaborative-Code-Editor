import { useEffect, useRef, useCallback } from 'react';
import { StompSubscription } from '@stomp/stompjs';
import { wsService } from '../services/websocketService';
import { useAppDispatch, useAppSelector } from '../store';
import { setActiveUsers, updateCursor, removeCursor, clearPresence } from '../store/presenceSlice';
import { updateFileRevision } from '../store/roomSlice';
import { OperationMessage, CursorMessage, PresenceMessage } from '../types';
import { getColorForUser, injectCursorStyles } from '../utils/cursorColors';

interface UseWebSocketOptions {
  roomId: string;
  fileId: string | null;
  onRemoteOperation?: (op: OperationMessage) => void;
}

export function useWebSocket({ roomId, fileId, onRemoteOperation }: UseWebSocketOptions) {
  const dispatch      = useAppDispatch();
  const token         = useAppSelector(s => s.auth.token);
  const currentUserId = useAppSelector(s => s.auth.user?.id);
  const subsRef       = useRef<StompSubscription[]>([]);

  const clearSubs = useCallback(() => {
    subsRef.current.forEach(s => s.unsubscribe());
    subsRef.current = [];
  }, []);

  useEffect(() => {
    if (!token || !roomId) return;

    let mounted = true;

    const setup = async () => {
      if (!wsService.isConnected()) {
        await wsService.connect(token);
      }
      if (!mounted) return;

      // Presence
      subsRef.current.push(
        wsService.subscribe(`/topic/room/${roomId}/presence`, msg => {
          const presence = msg as PresenceMessage;
          dispatch(setActiveUsers(presence.activeUsers));
          if (presence.type === 'LEAVE') {
            dispatch(removeCursor(presence.userId));
          }
        })
      );

      // Cursors
      subsRef.current.push(
        wsService.subscribe(`/topic/room/${roomId}/cursors`, msg => {
          const cursor = msg as CursorMessage;
          if (cursor.userId === currentUserId) return;
          const color = getColorForUser(cursor.userId);
          injectCursorStyles(cursor.userId, color, cursor.username);
          dispatch(updateCursor({ ...cursor, color }));
        })
      );

      // Server error messages
      subsRef.current.push(
        wsService.subscribe('/user/queue/errors', msg => {
          console.error('Server error:', msg);
        })
      );

      wsService.joinRoom(roomId);
    };

    setup().catch(console.error);

    return () => {
      mounted = false;
      clearSubs();
      dispatch(clearPresence());
      wsService.leaveRoom(roomId);
    };
  }, [token, roomId, dispatch, currentUserId, clearSubs]);

  // Subscribe to file-level operations
  useEffect(() => {
    if (!fileId || !wsService.isConnected()) return;

    const sub = wsService.subscribe(`/topic/file/${fileId}/operations`, msg => {
      const op = msg as OperationMessage;
      if (op.serverRevision !== undefined) {
        dispatch(updateFileRevision({ fileId, revision: op.serverRevision }));
      }
      onRemoteOperation?.(op);
    });

    subsRef.current.push(sub);
    return () => {
      sub.unsubscribe();
      subsRef.current = subsRef.current.filter(s => s !== sub);
    };
  }, [fileId, dispatch, onRemoteOperation]);

  const sendOperation = useCallback((op: OperationMessage) => {
    wsService.sendOperation(roomId, op);
  }, [roomId]);

  const sendCursor = useCallback((fileId: string, line: number, column: number) => {
    wsService.sendCursor(roomId, { fileId, line, column });
  }, [roomId]);

  return { sendOperation, sendCursor };
}
