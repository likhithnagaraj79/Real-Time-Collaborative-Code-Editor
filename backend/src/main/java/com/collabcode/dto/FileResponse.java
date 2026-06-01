package com.collabcode.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class FileResponse {
    private UUID id;
    private String name;
    private String language;
    private String content;
    private long revision;
    private UUID roomId;
    private Instant updatedAt;
}
