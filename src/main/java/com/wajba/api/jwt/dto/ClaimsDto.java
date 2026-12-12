package com.wajba.api.jwt.dto;

import com.wajba.api.jwt.enums.TokenType;
import lombok.Builder;

import java.time.Instant;

@Builder
public record ClaimsDto
        (
                Long userId,
                String role,
                String jti,
                String tokenType,
                Instant issuedAt,
                Instant expiredAt
        )
{
}
