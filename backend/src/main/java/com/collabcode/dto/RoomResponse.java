package com.collabcode.dto;

import com.collabcode.model.MemberRole;
import com.collabcode.model.RoomVisibility;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class RoomResponse {
    private UUID id;
    private String name;
    private String description;
    private RoomVisibility visibility;
    private String defaultLanguage;
    private UserDto owner;
    private MemberRole currentUserRole;
    private List<FileResponse> files;
    private int memberCount;
    private Instant createdAt;
}
