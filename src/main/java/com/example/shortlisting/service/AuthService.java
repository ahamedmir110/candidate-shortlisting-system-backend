package com.example.shortlisting.service;

import com.example.shortlisting.dto.auth.LoginRequestDto;
import com.example.shortlisting.dto.auth.RegisterRequestDto;
import com.example.shortlisting.exception.BadRequestException;
import com.example.shortlisting.model.User;
import com.example.shortlisting.model.enums.Role;
import com.example.shortlisting.repository.UserRepository;
import com.example.shortlisting.security.UserPrincipal;
import java.time.Instant;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager manager;

    public AuthService(UserRepository users, PasswordEncoder encoder, AuthenticationManager manager) {
        this.users = users;
        this.encoder = encoder;
        this.manager = manager;
    }

    /** Self-registration always creates a RECRUITER. */
    public User register(RegisterRequestDto dto) {
        return create(dto.name(), dto.email(), dto.password(), Role.RECRUITER);
    }

    public User create(String name, String email, String password, Role role) {
        if (users.existsByEmailIgnoreCase(email.trim())) {
            throw new BadRequestException("Email is already registered");
        }
        User user = new User();
        user.setName(name.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPasswordHash(encoder.encode(password));
        user.setRole(role);
        user.setCreatedAt(Instant.now());
        return users.save(user);
    }

    public UserPrincipal login(LoginRequestDto dto) {
        UserPrincipal principal = (UserPrincipal) manager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.email().trim(), dto.password())).getPrincipal();
        principal.getUser().setLastLoginAt(Instant.now());
        users.save(principal.getUser());
        return principal;
    }
}
