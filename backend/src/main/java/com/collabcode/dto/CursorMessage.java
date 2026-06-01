package com.collabcode.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CursorMessage {
    private String fileId;
    private int line;
    private int column;
    private UUID userId;
    private String username;
    private String avatarUrl;
    private String color;  // unique per-user hex color for cursor rendering
}
