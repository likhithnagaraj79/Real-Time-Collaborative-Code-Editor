package com.collabcode.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisPublisherService {

    // StringRedisTemplate sends the payload as raw UTF-8 bytes with no extra serialization,
    // which is what we want — the subscriber reads them back with new String(message.getBody()).
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper redisObjectMapper;

    public void publishOperation(String fileId, Object message) {
        publish("collab:ops:" + fileId, message);
    }

    public void publishPresence(String roomId, Object message) {
        publish("collab:presence:" + roomId, message);
    }

    private void publish(String channel, Object message) {
        try {
            String json = redisObjectMapper.writeValueAsString(message);
            stringRedisTemplate.convertAndSend(channel, json);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize message for channel {}", channel, e);
        }
    }
}
