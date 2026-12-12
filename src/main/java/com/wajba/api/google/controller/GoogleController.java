package com.wajba.api.google.controller;

import com.wajba.api.google.contract.IGoogleRegistrationAndLogin;
import com.wajba.api.google.dto.GoogleRegistrationDto;
import com.wajba.api.jwt.jwtService.AuthenticationCookieService;
import com.wajba.api.users.dto.authenticationDto.AuthenticationResponseDto;
import com.wajba.rateLimiter.RateLimiter;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class GoogleController
{
    private final IGoogleRegistrationAndLogin iGoogleRegistrationAndLogin;
    private final AuthenticationCookieService authenticationCookieService;

    public GoogleController(IGoogleRegistrationAndLogin iGoogleRegistrationAndLogin, AuthenticationCookieService authenticationCookieService)
    {
        this.iGoogleRegistrationAndLogin = iGoogleRegistrationAndLogin;
        this.authenticationCookieService = authenticationCookieService;
    }

    @RateLimiter(maxRequests = 10, windowSeconds = 60, perUser = false)
    @PostMapping("/completeUserRegistration")
    public ResponseEntity<String> completeUserRegistration(@Valid @RequestBody GoogleRegistrationDto googleRegistrationDto)
    {
        AuthenticationResponseDto tokens = iGoogleRegistrationAndLogin.completeUserRegistration(googleRegistrationDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, authenticationCookieService.access(tokens.accessToken()).toString())
                .header(HttpHeaders.SET_COOKIE, authenticationCookieService.refresh(tokens.refreshToken()).toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body("The user registration has been completed successfully.");
    }
}