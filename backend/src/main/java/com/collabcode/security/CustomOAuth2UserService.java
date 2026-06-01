package com.collabcode.security;

import com.collabcode.model.User;
import com.collabcode.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(request);
        Map<String, Object> attrs = oAuth2User.getAttributes();

        String githubId  = String.valueOf(attrs.get("id"));
        String username  = (String) attrs.get("login");
        String name      = (String) attrs.getOrDefault("name", username);
        String email     = (String) attrs.getOrDefault("email", "");
        String avatarUrl = (String) attrs.getOrDefault("avatar_url", "");

        User user = userRepository.findByGithubId(githubId)
                .map(existing -> updateUser(existing, name, email, avatarUrl))
                .orElseGet(() -> createUser(githubId, username, name, email, avatarUrl));

        return UserPrincipal.from(user).withAttributes(attrs);
    }

    private User updateUser(User user, String name, String email, String avatarUrl) {
        user.setName(name);
        user.setEmail(email);
        user.setAvatarUrl(avatarUrl);
        return userRepository.save(user);
    }

    private User createUser(String githubId, String username, String name, String email, String avatarUrl) {
        // Ensure username is unique
        String finalUsername = ensureUniqueUsername(username);
        User user = User.builder()
                .githubId(githubId)
                .username(finalUsername)
                .name(name)
                .email(email)
                .avatarUrl(avatarUrl)
                .build();
        return userRepository.save(user);
    }

    private String ensureUniqueUsername(String base) {
        if (!userRepository.existsByUsername(base)) {
            return base;
        }
        int suffix = 1;
        while (userRepository.existsByUsername(base + suffix)) {
            suffix++;
        }
        return base + suffix;
    }
}
