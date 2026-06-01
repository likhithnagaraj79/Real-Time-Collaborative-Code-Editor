package com.collabcode.controller;

import com.collabcode.dto.ApiResponse;
import com.collabcode.dto.UserDto;
import com.collabcode.model.User;
import com.collabcode.repository.UserRepository;
import com.collabcode.security.UserPrincipal;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> currentUser(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(toDto(principal)));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserDto>> getUser(@PathVariable UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
        return ResponseEntity.ok(ApiResponse.ok(UserDto.builder()
                .id(user.getId()).username(user.getUsername())
                .name(user.getName()).avatarUrl(user.getAvatarUrl()).build()));
    }

    private UserDto toDto(UserPrincipal p) {
        return UserDto.builder().id(p.getId()).username(p.getUsername())
                .email(p.getEmail()).avatarUrl(p.getAvatarUrl()).build();
    }
}
