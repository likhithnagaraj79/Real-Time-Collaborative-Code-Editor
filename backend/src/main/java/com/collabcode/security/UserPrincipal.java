package com.collabcode.security;

import com.collabcode.model.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.*;

@Getter
public class UserPrincipal implements UserDetails, OAuth2User {

    private final UUID id;
    private final String username;
    private final String email;
    private final String avatarUrl;
    private final Collection<? extends GrantedAuthority> authorities;
    private Map<String, Object> attributes;

    public UserPrincipal(UUID id, String username, String email, String avatarUrl,
                         Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.avatarUrl = avatarUrl;
        this.authorities = authorities;
    }

    public static UserPrincipal from(User user) {
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
        return new UserPrincipal(user.getId(), user.getUsername(), user.getEmail(),
                user.getAvatarUrl(), authorities);
    }

    public UserPrincipal withAttributes(Map<String, Object> attributes) {
        this.attributes = attributes;
        return this;
    }

    @Override public Map<String, Object> getAttributes() { return attributes; }
    @Override public String getName()                     { return username; }
    @Override public String getPassword()                 { return null; }
    @Override public boolean isAccountNonExpired()        { return true; }
    @Override public boolean isAccountNonLocked()         { return true; }
    @Override public boolean isCredentialsNonExpired()    { return true; }
    @Override public boolean isEnabled()                  { return true; }
}
