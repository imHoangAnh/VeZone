package com.vezone.identity.application.service;

import java.util.ArrayList;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vezone.identity.infrastructure.persistence.UserJpaRepository;

@Service
public class VeZoneUserDetailsService implements UserDetailsService {

    private final UserJpaRepository users;
    private final IdentityMapper mapper;

    public VeZoneUserDetailsService(UserJpaRepository users, IdentityMapper mapper) {
        this.users = users;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        var user = users.findByEmailIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found."));
        var session = mapper.toSession(user);
        var authorities = new ArrayList<SimpleGrantedAuthority>();
        session.roles().forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));
        session.permissions().forEach(permission -> authorities.add(new SimpleGrantedAuthority(permission)));
        return User.withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .disabled(!user.isEnabled())
                .authorities(authorities)
                .build();
    }
}
