package com.wajba.api.users.controller;

import com.wajba.api.jwt.jwtService.AuthenticationCookieService;
import com.wajba.api.profile.dto.UserPasswordsRequestDto;
import com.wajba.api.profile.dto.UserUpdatedDataRequestDto;
import com.wajba.api.users.contract.IUsers;
import com.wajba.api.users.dto.authenticationDto.AuthenticationRequestDto;
import com.wajba.api.users.dto.authenticationDto.AuthenticationResponseDto;
import com.wajba.api.users.dto.usersDto.ResetUserPasswordDto;
import com.wajba.api.users.dto.usersDto.UserRequestDto;
import com.wajba.api.users.model.UserPrincipal;
import com.wajba.rateLimiter.RateLimiter;
import com.wajba.shared.dto.ErrorResponseDto;
import com.wajba.shared.dto.ValidationErrorResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * HTTP entry point for account registration. Contains no business logic: it validates the request
 * shape (Bean Validation) and delegates to {@link IUsers}.
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Authentication", description = "Account registration and verification, and (in later phases) login, token refresh and logout.")
public class UsersSecurity
{
    private final IUsers iUsers;
    private final AuthenticationCookieService authenticationCookieService;

    public UsersSecurity(IUsers iUsers, AuthenticationCookieService authenticationCookieService)
    {
        this.iUsers = iUsers;
        this.authenticationCookieService = authenticationCookieService;
    }

    @PostMapping("/auth/checkExistingUser")
    @RateLimiter(maxRequests = 5, windowSeconds = 60)
    public ResponseEntity<Boolean> checkExistingUser(@RequestBody @Valid UserRequestDto userRequestDto)
    {
        iUsers.checkExistingUser(userRequestDto);
        return new ResponseEntity<>(true, HttpStatus.OK);
    }

    @PostMapping("/auth/register")
    @RateLimiter(maxRequests = 5, windowSeconds = 60)
    @Operation(
            operationId = "registerCustomer",
            summary = "Register a new customer account",
            description = """
                    Creates a **customer** account from three parts: credentials, profile and delivery address. \
                    This endpoint is public; no token is needed. Admin accounts can never be created here.
 
                    **What happens**
                    1. The body is validated field by field (see the schemas for every rule).
                    2. `password` and `confirmPassword` must be equal.
                    3. The email and the username must not be used by another account.
                    4. The password is hashed with BCrypt and never stored or returned in plain text.
                    5. The user, profile and address are saved together in one transaction.
 
                    The new account starts **unverified**. The email/SMS verification step is not available yet, \
                    so the account cannot be used to log in for now.
 
                    **Rate limit:** 5 requests per 60 seconds per IP address.
                    """)
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Credentials, profile and address of the new customer.",
            required = true,
            content = @Content(
                    schema = @Schema(implementation = UserRequestDto.class),
                    examples = @ExampleObject(
                            name = "Valid registration",
                            value = """
                                    {
                                      "userCredentialsDto": {
                                        "email": "sara@example.com",
                                        "password": "Str0ngPass!23",
                                        "confirmPassword": "Str0ngPass!23"
                                      },
                                      "userProfileDto": {
                                        "username": "sara_k",
                                        "phoneNumber": "+201001234567"
                                      },
                                      "userAddressDto": {
                                        "addressLine": "12 Nile Street",
                                        "street": "Nile St",
                                        "district": "Zamalek",
                                        "flat": "4B",
                                        "houseNumber": "12"
                                      }
                                    }
                                    """)))
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "The account was created (unverified).",
                    headers = {
                            @Header(name = "X-RateLimiter-Limit", description = "Maximum requests allowed in the window.",
                                    schema = @Schema(type = "integer", example = "5")),
                            @Header(name = "X-RateLimiter-Remaining", description = "Requests left in the current window.",
                                    schema = @Schema(type = "integer", example = "4"))
                    },
                    content = @Content(
                            mediaType = "text/plain",
                            schema = @Schema(type = "string"),
                            examples = @ExampleObject(value = "The user has been created and registered successfully."))),
            @ApiResponse(
                    responseCode = "400",
                    description = "A field is invalid, or the two passwords do not match. Nothing was saved.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ValidationErrorResponseDto.class),
                            examples = {
                                    @ExampleObject(
                                            name = "Invalid fields",
                                            value = """
                                                    {
                                                      "errorCode": 400,
                                                      "message": "The request has invalid fields, please correct them and try again.",
                                                      "errors": [
                                                        { "field": "userCredentialsDto.email", "message": "The email must look like name@example.com, with a domain ending such as .com." },
                                                        { "field": "userProfileDto.phoneNumber", "message": "The phone number must be in international format, like +201001234567." }
                                                      ]
                                                    }
                                                    """),
                                    @ExampleObject(
                                            name = "Passwords do not match",
                                            value = """
                                                    {
                                                      "errorCode": 400,
                                                      "message": "The password and confirm password don't match, please try again."
                                                    }
                                                    """)
                            })),
            @ApiResponse(
                    responseCode = "409",
                    description = "The email or the username is already used by another account.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDto.class),
                            examples = {
                                    @ExampleObject(name = "Email taken", value = "{ \"errorCode\": 409, \"message\": \"The email already exists.\" }"),
                                    @ExampleObject(name = "Username taken", value = "{ \"errorCode\": 409, \"message\": \"The username already exists.\" }")
                            })),
            @ApiResponse(
                    responseCode = "429",
                    description = "Too many requests from this client. Wait and try again.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDto.class),
                            examples = @ExampleObject(value = "{ \"errorCode\": 429, \"message\": \"Too many requests, please try again later.\" }")))
    })
    public ResponseEntity<String> register(@Valid @RequestBody UserRequestDto userRequestDto)
    {
        iUsers.register(userRequestDto);
        return new ResponseEntity<>("The user has been created and registered successfully.", HttpStatus.CREATED);
    }

    @RateLimiter(maxRequests = 10, windowSeconds = 60, perUser = false)
    @PostMapping("/auth/login")
    public ResponseEntity<String> login
            (
                    @Valid @RequestBody AuthenticationRequestDto authenticationRequestDto
            )
    {
        AuthenticationResponseDto authenticationResponseDto = iUsers.login(authenticationRequestDto);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, authenticationCookieService.access(authenticationResponseDto.accessToken()).toString())
                .header(HttpHeaders.SET_COOKIE, authenticationCookieService.refresh(authenticationResponseDto.refreshToken()).toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body("Logged in successfully.");
    }

    @RateLimiter(maxRequests = 20, windowSeconds = 60, perUser = false)
    @PostMapping("/auth/refresh")
    public ResponseEntity<String> refreshToken
            (
                    @CookieValue(name = AuthenticationCookieService.REFRESH_COOKIE, required = false) String refreshToken
            )
    {
        AuthenticationResponseDto tokens = iUsers.refreshToken(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, authenticationCookieService.access(tokens.accessToken()).toString())
                .header(HttpHeaders.SET_COOKIE, authenticationCookieService.refresh(tokens.refreshToken()).toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body("The session has been refreshed.");
    }

    @RateLimiter(maxRequests = 10, windowSeconds = 60, perUser = false)
    @PostMapping("/registerNewAdmin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> registerNewAdmin(@RequestBody UserRequestDto userRequestDto)
    {
        iUsers.registerNewAdmin(userRequestDto);
        return new ResponseEntity<>("The user admin has been registered successfully.", HttpStatus.OK);
    }

    @RateLimiter(maxRequests = 10, windowSeconds = 60, perUser = true)
    @PostMapping("/updateAdmin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> updateAdmin(@AuthenticationPrincipal UserPrincipal userPrincipal, @RequestBody UserUpdatedDataRequestDto userUpdatedDataRequestDto)
    {
        iUsers.updateAdmin(userPrincipal.getId(), userUpdatedDataRequestDto);
        return new ResponseEntity<>("The user admin has been updated successfully.", HttpStatus.OK);
    }

    @RateLimiter(maxRequests = 10, windowSeconds = 60, perUser = false)
    @PutMapping("/password/reset")
    public ResponseEntity<String> resetUserPassword(@Valid @RequestBody ResetUserPasswordDto resetUserPasswordDto)
    {
        iUsers.resetPassword(resetUserPasswordDto);
        return new ResponseEntity<>("The password has been reset successfully, please log in.", HttpStatus.OK);
    }
}
