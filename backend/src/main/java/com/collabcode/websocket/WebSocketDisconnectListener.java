package com.collabcode.websocket;

import com.collabcode.service.PresenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketDisconnectListener {

    private final PresenceService presenceService;

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Map<String, Object> attrs = accessor.getSessionAttributes();
        if (attrs == null) return;

        String roomIdStr = (String) attrs.get("roomId");
        String userIdStr = (String) attrs.get("userId");

        if (roomIdStr != null && userIdStr != null) {
            try {
                UUID roomId = UUID.fromString(roomIdStr);
                UUID userId = UUID.fromString(userIdStr);
                log.info("WebSocket disconnect: user {} left room {}", userId, roomId);
                presenceService.userLeft(roomId, userId);
            } catch (IllegalArgumentException e) {
                log.warn("Invalid UUID in disconnect session attrs", e);
            }
        }
    }
}
