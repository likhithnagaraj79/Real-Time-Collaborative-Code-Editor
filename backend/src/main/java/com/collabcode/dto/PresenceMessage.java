package com.collabcode.dto;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PresenceMessage {

    public enum EventType { JOIN, LEAVE }

    private EventType type;
    private UUID userId;
    private String username;
    private String avatarUrl;
    private UUID roomId;
    private List<UserDto> activeUsers;
}
