package com.collabcode.controller;

import com.collabcode.dto.ApiResponse;
import com.collabcode.dto.AuthResponse;
import com.collabcode.dto.UserDto;
import com.collabcode.service.AuthService;
import com.collabcode.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * After OAuth2 success the frontend calls this to exchange its token for user info.
     * The token was already set in the SecurityContext by JwtAuthenticationFilter.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> me(@AuthenticationPrincipal UserPrincipal principal) {
        UserDto dto = UserDto.builder()
                .id(principal.getId())
                .username(principal.getUsername())
                .email(principal.getEmail())
                .avatarUrl(principal.getAvatarUrl())
                .build();
        return ResponseEntity.ok(ApiResponse.ok(dto));
    }

    /**
     * Refresh token endpoint (issues a new JWT, same user).
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(authService.buildAuthResponse(principal)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        // Stateless JWT: client discards the token. No server-side session to invalidate.
        return ResponseEntity.ok(ApiResponse.ok("Logged out successfully", null));
    }
}
