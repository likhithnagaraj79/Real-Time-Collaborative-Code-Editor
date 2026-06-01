package com.collabcode.service;

import com.collabcode.dto.AuthResponse;
import com.collabcode.dto.UserDto;
import com.collabcode.security.JwtTokenProvider;
import com.collabcode.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final JwtTokenProvider tokenProvider;

    public AuthResponse buildAuthResponse(UserPrincipal principal) {
        String token = tokenProvider.generateToken(principal);
        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationMs() / 1000)
                .user(UserDto.builder()
                        .id(principal.getId())
                        .username(principal.getUsername())
                        .email(principal.getEmail())
                        .avatarUrl(principal.getAvatarUrl())
                        .build())
                .build();
    }
}
