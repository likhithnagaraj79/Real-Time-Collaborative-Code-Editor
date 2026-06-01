package com.collabcode.service;

import com.collabcode.dto.OperationMessage;
import com.collabcode.dto.PresenceMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisSubscriberService implements MessageListener {

    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper redisObjectMapper;

    /**
     * Called by Spring Redis listener for every message on subscribed channels.
     * Routes to the appropriate STOMP topic so all connected WebSocket clients receive it.
     */
    @Override
    public void onMessage(Message message, byte[] pattern) {
        String channel = new String(message.getChannel());
        String body    = new String(message.getBody());

        try {
            if (channel.startsWith("collab:ops:")) {
                String fileId = channel.substring("collab:ops:".length());
                OperationMessage op = redisObjectMapper.readValue(body, OperationMessage.class);
                messagingTemplate.convertAndSend("/topic/file/" + fileId + "/operations", op);

            } else if (channel.startsWith("collab:presence:")) {
                String roomId = channel.substring("collab:presence:".length());
                PresenceMessage presence = redisObjectMapper.readValue(body, PresenceMessage.class);
                messagingTemplate.convertAndSend("/topic/room/" + roomId + "/presence", presence);
            }
        } catch (Exception e) {
            log.error("Failed to route Redis message from channel {}", channel, e);
        }
    }
}
