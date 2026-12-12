package com.wajba.api.token.contract;

import java.time.Duration;
import java.time.Instant;

public interface ITokenBlacklistService
{
    public void blacklist(String jti, Instant duration);
    public Boolean isBlacklisted(String jti);
    public void revokeAll(Long userId, Duration ttl);
    public Boolean isRevoked(Long userId, Instant tokenIssuedAt);
    public Boolean markUsedOnce(String jti, Instant expiresAt);
}
