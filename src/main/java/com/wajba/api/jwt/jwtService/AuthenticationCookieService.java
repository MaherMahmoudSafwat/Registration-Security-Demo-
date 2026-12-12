package com.wajba.api.jwt.jwtService;

import com.wajba.api.jwt.enums.TokenType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class AuthenticationCookieService
{
    public static final String ACCESS_COOKIE = "access_token";
    public static final String REFRESH_COOKIE = "refresh_token";

    private final JwtService jwtService;
    private final Boolean cookieSecure;

    public AuthenticationCookieService(JwtService jwtService, @Value("${wajba.cookie.secure}") Boolean cookieSecure)
    {
        this.jwtService = jwtService;
        this.cookieSecure = cookieSecure;
    }

    public ResponseCookie access(String token)
    {
        return build(ACCESS_COOKIE, token, "/", jwtService.getTtl(TokenType.ACCESS_TOKEN));
    }

    public ResponseCookie refresh(String token)
    {
        return build(REFRESH_COOKIE, token, "/api/v1/auth", jwtService.getTtl(TokenType.REFRESH_TOKEN));
    }

    private ResponseCookie build(String name, String value, String path, Duration maxAge)
    {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path(path)
                .maxAge(maxAge)
                .build();
    }

    public ResponseCookie clearAccess()
    {
        return build(ACCESS_COOKIE, "", "/", Duration.ZERO);
    }

    public ResponseCookie clearRefresh()
    {
        return build(REFRESH_COOKIE, "", "/api/v1/auth", Duration.ZERO);
    }
}
