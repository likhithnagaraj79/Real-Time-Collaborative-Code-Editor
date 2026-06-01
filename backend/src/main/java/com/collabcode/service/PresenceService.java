package com.collabcode.service;

import com.collabcode.dto.PresenceMessage;
import com.collabcode.dto.UserDto;
import com.collabcode.model.User;
import com.collabcode.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PresenceService {

    private static final String PRESENCE_KEY_PREFIX = "presence:room:";

    private final RedisTemplate<String, Object> redisTemplate;
    private final UserRepository userRepository;
    private final RedisPublisherService publisher;

    public void userJoined(UUID roomId, UUID userId) {
        String key = PRESENCE_KEY_PREFIX + roomId;
        redisTemplate.opsForSet().add(key, userId.toString());

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;

        PresenceMessage msg = PresenceMessage.builder()
                .type(PresenceMessage.EventType.JOIN)
                .userId(userId)
                .username(user.getUsername())
                .avatarUrl(user.getAvatarUrl())
                .roomId(roomId)
                .activeUsers(getActiveUsers(roomId))
                .build();

        publisher.publishPresence(roomId.toString(), msg);
    }

    public void userLeft(UUID roomId, UUID userId) {
        String key = PRESENCE_KEY_PREFIX + roomId;
        redisTemplate.opsForSet().remove(key, userId.toString());

        User user = userRepository.findById(userId).orElse(null);

        PresenceMessage msg = PresenceMessage.builder()
                .type(PresenceMessage.EventType.LEAVE)
                .userId(userId)
                .username(user != null ? user.getUsername() : "unknown")
                .roomId(roomId)
                .activeUsers(getActiveUsers(roomId))
                .build();

        publisher.publishPresence(roomId.toString(), msg);
    }

    public List<UserDto> getActiveUsers(UUID roomId) {
        String key = PRESENCE_KEY_PREFIX + roomId;
        Set<Object> members = redisTemplate.opsForSet().members(key);
        if (members == null || members.isEmpty()) return Collections.emptyList();

        List<UserDto> result = new ArrayList<>();
        for (Object member : members) {
            try {
                UUID uid = UUID.fromString(member.toString());
                userRepository.findById(uid).map(u -> UserDto.builder()
                        .id(u.getId())
                        .username(u.getUsername())
                        .name(u.getName())
                        .avatarUrl(u.getAvatarUrl())
                        .build()).ifPresent(result::add);
            } catch (IllegalArgumentException e) {
                log.warn("Invalid UUID in presence set for room {}: {}", roomId, member);
            }
        }
        return result;
    }
}
