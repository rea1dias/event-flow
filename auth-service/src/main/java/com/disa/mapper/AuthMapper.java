package com.disa.mapper;

import com.disa.domain.model.Role;
import com.disa.eventflow.auth.model.AuthResponse;
import com.disa.infrastructure.entity.AuthUser;

import java.time.Instant;
import java.time.ZoneOffset;

public final class AuthMapper {

    private AuthMapper() {
    }

    public static AuthResponse withTokens(
            AuthUser user,
            String accessToken,
            Instant accessTokenExpiresAt
    ) {
        return new AuthResponse(
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRoles().stream().map(Role::name).toList(),
                user.getStatus().name(),
                accessToken,
                accessTokenExpiresAt.atOffset(ZoneOffset.UTC)
        );
    }
}
