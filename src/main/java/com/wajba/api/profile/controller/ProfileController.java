package com.wajba.api.profile.controller;

import com.wajba.api.jwt.jwtService.AuthenticationCookieService;
import com.wajba.api.profile.contract.IUserProfile;
import com.wajba.api.profile.dto.UserPasswordsRequestDto;
import com.wajba.api.profile.dto.UserProfileResponseDto;
import com.wajba.api.profile.dto.UserUpdatedDataRequestDto;
import com.wajba.api.users.model.UserPrincipal;
import com.wajba.rateLimiter.RateLimiter;
import com.wajba.shared.exception.ValidationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ProfileController
{
    private final IUserProfile iUserProfile;
    private final AuthenticationCookieService authenticationCookieService;

    public ProfileController(IUserProfile iUserProfile, AuthenticationCookieService authenticationCookieService)
    {
        this.iUserProfile = iUserProfile;
        this.authenticationCookieService = authenticationCookieService;
    }

    @RateLimiter(maxRequests = 10, windowSeconds = 60, perUser = true)
    @GetMapping("/users/me")
    public ResponseEntity<UserProfileResponseDto> getUserProfile
            (
                    @AuthenticationPrincipal UserPrincipal userPrincipal
            )
    {
        if(userPrincipal == null)
        {
            throw new ValidationException("Authentication is required.");
        }
        return new ResponseEntity<>(iUserProfile.getUserProfile(userPrincipal.getId()), HttpStatus.OK);
    }

    @RateLimiter(maxRequests = 10, windowSeconds = 60, perUser = true)
    @PatchMapping("/users/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<String> updateUserProfile
            (
                    @AuthenticationPrincipal UserPrincipal userPrincipal,
                    @RequestBody UserUpdatedDataRequestDto userUpdatedDataRequestDto
            )
    {
        iUserProfile.updateUserProfile(userPrincipal.getId(), userUpdatedDataRequestDto);
        return new ResponseEntity<>("The user profile has been updated successfully.", HttpStatus.OK);
    }

    @RateLimiter(maxRequests = 30, windowSeconds = 60, perUser = true)
    @PutMapping("/users/changePassword")
    public ResponseEntity<String> changeUserPassword
            (
                    @AuthenticationPrincipal UserPrincipal userPrincipal,
                    @RequestBody UserPasswordsRequestDto userPasswordsRequestDto
            )
    {
        iUserProfile.changeUserPassword(userPrincipal.getId(), userPasswordsRequestDto);
        return new ResponseEntity<>("The user password has been changed successfully.", HttpStatus.OK);
    }

    @RateLimiter(maxRequests = 30, windowSeconds = 60, perUser = true)
    @PostMapping("/auth/logout")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<String> logout
            (
                    @CookieValue(name = "access_token", required = false) String accessToken,
                    @CookieValue(name = "refresh_token", required = false) String refreshToken
            )
    {
        iUserProfile.logout(accessToken, refreshToken);
        return ResponseEntity.ok()
                        .header(HttpHeaders.SET_COOKIE, authenticationCookieService.clearAccess().toString())
                        .header(HttpHeaders.SET_COOKIE, authenticationCookieService.clearRefresh().toString())
                        .body("The user has logged out successfully.");

    }

    @RateLimiter(maxRequests = 30, windowSeconds = 60, perUser = true)
    @PostMapping("/auth/logoutAll")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<String> logoutAll
            (
                    @AuthenticationPrincipal UserPrincipal userPrincipal
            )
    {
        iUserProfile.logoutAll(userPrincipal.getId());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, authenticationCookieService.clearAccess().toString())
                .header(HttpHeaders.SET_COOKIE, authenticationCookieService.clearRefresh().toString())
                .body("The user has logged out from all the devices successfully.");
    }
}
