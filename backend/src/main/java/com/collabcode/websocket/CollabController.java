package com.collabcode.websocket;

import com.collabcode.dto.CursorMessage;
import com.collabcode.dto.OperationMessage;
import com.collabcode.dto.PresenceMessage;
import com.collabcode.security.UserPrincipal;
import com.collabcode.service.OperationService;
import com.collabcode.service.PresenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

import java.util.UUID;

@Slf4j
@Controller
@RequiredArgsConstructor
public class CollabController {

    private final OperationService operationService;
    private final PresenceService presenceService;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Client sends an OT operation.
     * Flow: transform → apply → persist (async) → publish to Redis → broadcast via RedisSubscriberService
     */
    @MessageMapping("/room/{roomId}/operation")
    public void handleOperation(@DestinationVariable UUID roomId,
                                @Payload OperationMessage message,
                                @AuthenticationPrincipal UserPrincipal principal) {
        log.debug("Operation from {} in room {}: {} @ pos {}",
                principal.getUsername(), roomId, message.getType(), message.getPosition());
        operationService.applyOperation(roomId, message, principal);
    }

    /**
     * Client broadcasts cursor position to all room members.
     */
    @MessageMapping("/room/{roomId}/cursor")
    public void handleCursor(@DestinationVariable UUID roomId,
                             @Payload CursorMessage message,
                             @AuthenticationPrincipal UserPrincipal principal) {
        message.setUserId(principal.getId());
        message.setUsername(principal.getUsername());
        message.setAvatarUrl(principal.getAvatarUrl());
        messagingTemplate.convertAndSend("/topic/room/" + roomId + "/cursors", message);
    }

    /**
     * Client announces it has joined the room (after WebSocket connect + room load).
     */
    @MessageMapping("/room/{roomId}/join")
    public void handleJoin(@DestinationVariable UUID roomId,
                           @AuthenticationPrincipal UserPrincipal principal,
                           SimpMessageHeaderAccessor headerAccessor) {
        log.info("User {} joined room {}", principal.getUsername(), roomId);
        presenceService.userJoined(roomId, principal.getId());

        // Store roomId in session so we can clean up on disconnect
        if (headerAccessor.getSessionAttributes() != null) {
            headerAccessor.getSessionAttributes().put("roomId", roomId.toString());
            headerAccessor.getSessionAttributes().put("userId", principal.getId().toString());
        }
    }

    /**
     * Client sends explicit leave (tab close is handled by WebSocketDisconnectListener).
     */
    @MessageMapping("/room/{roomId}/leave")
    public void handleLeave(@DestinationVariable UUID roomId,
                            @AuthenticationPrincipal UserPrincipal principal) {
        log.info("User {} left room {}", principal.getUsername(), roomId);
        presenceService.userLeft(roomId, principal.getId());
    }

    @MessageExceptionHandler
    @SendToUser("/queue/errors")
    public String handleException(Throwable ex) {
        log.error("WebSocket message handling error", ex);
        return ex.getMessage();
    }
}
