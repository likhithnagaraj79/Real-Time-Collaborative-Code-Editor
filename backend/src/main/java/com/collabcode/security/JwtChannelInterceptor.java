package com.collabcode.security;

import com.collabcode.model.User;
import com.collabcode.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() != StompCommand.CONNECT) {
            return message;
        }

        String token = extractToken(accessor);
        if (!StringUtils.hasText(token) || !tokenProvider.validateToken(token)) {
            log.warn("WebSocket CONNECT rejected — invalid or missing JWT");
            return message; // Spring Security will deny the session if auth is null
        }

        try {
            UUID userId = tokenProvider.getUserIdFromToken(token);
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                UserPrincipal principal = UserPrincipal.from(user);
                accessor.setUser(new UsernamePasswordAuthenticationToken(
                        principal, null, principal.getAuthorities()));
            }
        } catch (Exception e) {
            log.error("Failed to authenticate WebSocket CONNECT", e);
        }
        return message;
    }

    private String extractToken(StompHeaderAccessor accessor) {
        // Client sends: Authorization: Bearer <token>
        String authHeader = accessor.getFirstNativeHeader("Authorization");
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return accessor.getFirstNativeHeader("token");
    }
}
