package com.wajba.api.jwt.contract;

import com.wajba.api.jwt.dto.ClaimsDto;
import com.wajba.api.jwt.enums.TokenType;
import org.springframework.security.core.userdetails.UserDetails;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

public interface IJwt
{
    public String generateToken(Long userId, String role, TokenType tokenType);
    public Duration getTtl(TokenType tokenType);
    public ClaimsDto extractAllClaims(String token);
}
