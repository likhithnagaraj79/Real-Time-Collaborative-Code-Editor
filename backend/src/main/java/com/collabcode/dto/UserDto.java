package com.collabcode.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class UserDto {
    private UUID id;
    private String username;
    private String name;
    private String email;
    private String avatarUrl;
}
