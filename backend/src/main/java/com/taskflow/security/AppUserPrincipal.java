package com.taskflow.security;

import com.taskflow.entity.Role;
import com.taskflow.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public record AppUserPrincipal(Long id, String username, String passwordHash, Role role,
                               boolean approved, int tokenVersion) implements UserDetails {

    public static AppUserPrincipal from(User u) {
        return new AppUserPrincipal(u.getId(), u.getUsername(), u.getPassword(), u.getRole(),
                u.isApproved(), u.getTokenVersion());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() { return passwordHash; }

    @Override
    public String getUsername() { return username; }

    @Override
    public boolean isEnabled() { return approved; }

    @Override
    public String toString() { return "AppUserPrincipal[id=" + id + "]"; }
}
