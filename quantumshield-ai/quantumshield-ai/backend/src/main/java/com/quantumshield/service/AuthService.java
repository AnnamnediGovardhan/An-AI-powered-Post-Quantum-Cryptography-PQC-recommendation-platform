package com.quantumshield.service;

import com.quantumshield.domain.Role;
import com.quantumshield.domain.User;
import com.quantumshield.dto.AuthDtos.*;
import com.quantumshield.repository.RoleRepository;
import com.quantumshield.repository.UserRepository;
import com.quantumshield.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AuthenticationManager authManager;

    public AuthService(UserRepository users, RoleRepository roles, PasswordEncoder encoder,
                       JwtService jwt, AuthenticationManager authManager) {
        this.users = users;
        this.roles = roles;
        this.encoder = encoder;
        this.jwt = jwt;
        this.authManager = authManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (users.existsByUsername(req.username()))
            throw new IllegalArgumentException("Username already taken");
        if (users.existsByEmail(req.email()))
            throw new IllegalArgumentException("Email already registered");

        Set<String> requested = (req.roles() == null || req.roles().isEmpty())
                ? Set.of("ROLE_VIEWER")
                : req.roles().stream()
                    .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r.toUpperCase())
                    .collect(Collectors.toSet());

        Set<Role> resolved = new HashSet<>();
        for (String r : requested) {
            resolved.add(roles.findByName(r)
                    .orElseThrow(() -> new IllegalArgumentException("Unknown role: " + r)));
        }

        User u = new User();
        u.setUsername(req.username());
        u.setEmail(req.email());
        u.setPasswordHash(encoder.encode(req.password()));
        u.setRoles(resolved);
        users.save(u);

        return issue(u.getUsername(), u.getId(),
                resolved.stream().map(Role::getName).collect(Collectors.toSet()));
    }

    public AuthResponse login(LoginRequest req) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password()));
        User u = users.findByUsername(auth.getName()).orElseThrow();
        Set<String> roleNames = u.getRoles().stream().map(Role::getName).collect(Collectors.toSet());
        return issue(u.getUsername(), u.getId(), roleNames);
    }

    private AuthResponse issue(String username, Long id, Set<String> roleNames) {
        String token = jwt.generateToken(username, id, List.copyOf(roleNames));
        return new AuthResponse(token, "Bearer", jwt.getAccessTtlSeconds(), username, roleNames);
    }
}
