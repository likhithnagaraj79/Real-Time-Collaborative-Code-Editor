import React, { useEffect, useCallback, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useAppDispatch, useAppSelector } from '../../store';
import { setCurrentRoom, setActiveFile, addFile, removeFile } from '../../store/roomSlice';
import { roomService } from '../../services/roomService';
import { fileService } from '../../services/fileService';
import { CreateFileInput, RoomFile } from '../../types';
import { ExecutionResult } from '../../services/executionService';
import CollaborativeEditor from '../editor/CollaborativeEditor';
import OutputPanel from '../editor/OutputPanel';
import FileTree from './FileTree';
import PresenceBar from './PresenceBar';
import SnapshotPanel from './SnapshotPanel';

export default function RoomPage() {
  const { roomId }  = useParams<{ roomId: string }>();
  const dispatch    = useAppDispatch();
  const navigate    = useNavigate();
  const currentRoom = useAppSelector(s => s.room.currentRoom);
  const activeFile  = useAppSelector(s => s.room.activeFile);
  const loading     = useAppSelector(s => s.room.loading);

  const [execResult, setExecResult]   = useState<ExecutionResult | null>(null);
  const [execLoading, setExecLoading] = useState(false);

  const canEdit = !currentRoom?.currentUserRole ||
    ['OWNER', 'EDITOR'].includes(currentRoom.currentUserRole ?? '');

  useEffect(() => {
    if (!roomId) return;
    roomService.getRoom(roomId)
      .then(room => dispatch(setCurrentRoom(room)))
      .catch(() => navigate('/rooms', { replace: true }));
    return () => { dispatch(setCurrentRoom(null)); };
  }, [roomId, dispatch, navigate]);

  const handleSelectFile = useCallback((file: RoomFile) => {
    dispatch(setActiveFile(file));
    setExecResult(null);
  }, [dispatch]);

  const handleCreateFile = useCallback(async (input: CreateFileInput) => {
    if (!roomId) return;
    const file = await fileService.createFile(roomId, input);
    dispatch(addFile(file));
    dispatch(setActiveFile(file));
  }, [roomId, dispatch]);

  const handleDeleteFile = useCallback(async (fileId: string) => {
    if (!roomId) return;
    await fileService.deleteFile(roomId, fileId);
    dispatch(removeFile(fileId));
    setExecResult(null);
  }, [roomId, dispatch]);

  const handleExecutionResult = useCallback((result: ExecutionResult) => {
    setExecResult(result);
    setExecLoading(false);
  }, []);

  if (loading || !currentRoom) {
    return <div className="centered"><div className="spinner" /></div>;
  }

  return (
    <div className="room-page">
      <div className="room-header">
        <div className="room-header-left">
          <button className="back-btn" onClick={() => navigate('/rooms')}>← Rooms</button>
          <h2 className="room-title">{currentRoom.name}</h2>
          <span className={`room-badge ${currentRoom.visibility.toLowerCase()}`}>
            {currentRoom.visibility}
          </span>
        </div>
        <PresenceBar />
      </div>

      <div className="room-body">
        {/* Left sidebar: file tree + snapshots */}
        <div className="sidebar">
          <FileTree
            files={currentRoom.files ?? []}
            activeFileId={activeFile?.id ?? null}
            onSelect={handleSelectFile}
            onCreate={handleCreateFile}
            onDelete={handleDeleteFile}
            canEdit={canEdit}
          />
          {activeFile && roomId && (
            <SnapshotPanel roomId={roomId} fileId={activeFile.id} canEdit={canEdit} />
          )}
        </div>

        {/* Right: editor + output panel */}
        <div className="editor-area">
          {activeFile ? (
            <>
              <CollaborativeEditor
                key={activeFile.id}
                file={activeFile}
                roomId={currentRoom.id}
                readOnly={!canEdit}
                onExecutionResult={handleExecutionResult}
              />
              <OutputPanel
                result={execResult}
                loading={execLoading}
                onClear={() => setExecResult(null)}
              />
            </>
          ) : (
            <div className="editor-empty">
              <p>Select a file to start editing</p>
              {canEdit && (
                <button
                  className="btn btn-primary"
                  onClick={() => handleCreateFile({ name: 'main.js', language: 'javascript' })}
                >
                  Create first file
                </button>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
