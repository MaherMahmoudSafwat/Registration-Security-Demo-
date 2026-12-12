package com.wajba.api.jwt.jwtService;

import com.wajba.api.jwt.contract.IJwt;
import com.wajba.api.jwt.dto.ClaimsDto;
import com.wajba.api.jwt.enums.TokenType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
public class JwtService implements IJwt
{

    private static final String TOKEN_TYPE_CLAIM = "tokenType";

    private final SecretKey secretKey;
    private final Duration accessTtl;
    private final Duration refreshTtl;

    public JwtService
            (
                    @Value("${wajba.jwt.secret}") String secret,
                    @Value("${wajba.jwt.access-token-minutes}") Long accessTokenMinutes,
                    @Value("${wajba.jwt.refresh-token-days}") Long refreshTokenDays
            )
    {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTtl = Duration.ofMinutes(accessTokenMinutes);
        this.refreshTtl = Duration.ofDays(refreshTokenDays);
    }

    @Override
    public String generateToken(Long userId, String role, TokenType tokenType)
    {
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(String.valueOf(userId))
                .claim("role", role)
                .claim(TOKEN_TYPE_CLAIM, tokenType.name())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(Date.from(Instant.now().plus(getTtl(tokenType))))
                .signWith(secretKey)
                .issuer("wajba-api")
                .compact();
    }

    @Override
    public Duration getTtl(TokenType tokenType)
    {
        return TokenType.REFRESH_TOKEN.equals(tokenType) ? refreshTtl : accessTtl;
    }

    @Override
    public ClaimsDto extractAllClaims(String token)
    {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return ClaimsDto.builder()
                .userId(Long.parseLong(claims.getSubject()))
                .role(claims.get("role",String.class))
                .jti(claims.getId())
                .tokenType(claims.get("tokenType",String.class))
                .issuedAt(claims.getIssuedAt().toInstant())
                .expiredAt(claims.getExpiration().toInstant())
                .build();
    }
}
