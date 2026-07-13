package com.disa.service;

import com.disa.domain.model.AccountStatus;
import com.disa.domain.model.Role;
import com.disa.eventflow.auth.model.AuthResponse;
import com.disa.eventflow.auth.model.LoginRequest;
import com.disa.eventflow.auth.model.RegisterRequest;
import com.disa.eventflow.auth.model.UpdateRequest;
import com.disa.exception.AccessDeniedException;
import com.disa.exception.NotFoundException;
import com.disa.infrastructure.entity.AuthUser;
import com.disa.infrastructure.repository.AuthUserRepository;
import com.disa.mapper.AuthMapper;
import com.disa.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthUserRepository authUserRepository;
    private final JwtService jwtService;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());
        Set<Role> roles = Set.of(Role.USER);
        AuthUser user = new AuthUser(
                request.getFirstName(),
                request.getLastName(),
                email,
                encoder.encode(request.getPassword()),
                roles,
                AccountStatus.ACTIVE);
        return createAuthResponse(authUserRepository.save(user));
    }

    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.getEmail());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.getPassword()));
        AuthUser user = authUserRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found: " + email));
        if (user.getStatus().equals(AccountStatus.BLOCKED)) {
            throw new AccessDeniedException("User is blocked");
        }
        return createAuthResponse(user);
    }

    @Transactional
    public AuthResponse update(UpdateRequest request) {
        String email = normalizeEmail(request.getEmail());
        AuthUser user = authUserRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found: " + email));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        return createAuthResponse(authUserRepository.save(user));
    }

    public String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public AuthResponse createAuthResponse(AuthUser user) {
        Instant expiresAt = jwtService.expiresAt();
        String accessToken = jwtService.generateToken(user, expiresAt);
        return AuthMapper.withTokens(user, accessToken, expiresAt);
    }

}
