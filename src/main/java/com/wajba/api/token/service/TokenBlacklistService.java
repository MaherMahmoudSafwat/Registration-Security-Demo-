package com.wajba.api.token.service;

import com.wajba.api.token.contract.ITokenBlacklistService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class TokenBlacklistService implements ITokenBlacklistService
{
    private final String PREFIX_SINGLE_ACCOUNT = "blacklist:";
    private final String PREFIX_MULTIPLE_ACCOUNT = "revoked-before:";
    private final StringRedisTemplate stringRedisTemplate;

    public TokenBlacklistService(StringRedisTemplate stringRedisTemplate)
    {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public void blacklist(String jti, Instant expiresAt)
    {
        Duration ttl = Duration.between(Instant.now(), expiresAt);
        if(ttl.isNegative() || ttl.isZero())
        {
            return;
        }
        stringRedisTemplate.opsForValue().set(PREFIX_SINGLE_ACCOUNT+jti, "logout", ttl);
    }

    @Override
    public Boolean isBlacklisted(String jti)
    {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(PREFIX_SINGLE_ACCOUNT + jti));
    }

    @Override
    public void revokeAll(Long userId, Duration ttl)
    {
        stringRedisTemplate.opsForValue().set(PREFIX_MULTIPLE_ACCOUNT+userId, String.valueOf(Instant.now().getEpochSecond()),ttl);
    }

    @Override
    public Boolean isRevoked(Long userId, Instant tokenIssuedAt)
    {
        String value = stringRedisTemplate.opsForValue().get(PREFIX_MULTIPLE_ACCOUNT+userId);
        return value != null && tokenIssuedAt.getEpochSecond() < Long.parseLong(value);
    }

    @Override
    public Boolean markUsedOnce(String jti, Instant expiresAt)
    {
        Duration ttl = Duration.between(Instant.now(), expiresAt);
        if (ttl.isNegative() || ttl.isZero())
        {
            return false; // the token is already expired
        }
        return Boolean.TRUE.equals(
                stringRedisTemplate.opsForValue().setIfAbsent(PREFIX_SINGLE_ACCOUNT + jti, "used", ttl));
    }
}
