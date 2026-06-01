package com.collabcode.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class SnapshotDto {
    private String key;
    private String filename;
    private long sizeBytes;
    private Instant createdAt;
}
