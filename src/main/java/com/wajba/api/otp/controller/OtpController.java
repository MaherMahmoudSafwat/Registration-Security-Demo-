package com.wajba.api.otp.controller;

import com.wajba.api.otp.contract.IOtp;
import com.wajba.api.otp.dto.RequestOtpDto;
import com.wajba.api.otp.dto.VerifyCodeDto;
import com.wajba.api.users.contract.IUsers;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Sends one-time verification codes by email or SMS. Contains no business logic. */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Verification codes", description = "Request a one-time code by email or SMS to verify an email, a phone number, or to reset a password.")
public class OtpController
{
    private final IOtp iOtp;
    private final IUsers iUsers;

    public OtpController(IOtp iOtp, IUsers iUsers)
    {
        this.iOtp = iOtp;
        this.iUsers = iUsers;
    }

    @PostMapping("/otp/getCode")
    @RateLimiter(maxRequests = 3, windowSeconds = 60)
    @Operation(
            operationId = "requestVerificationCode",
            summary = "Send a verification code",
            description = """
                    Sends a **six-digit code** to an email address or a phone number. This endpoint is public; \
                    no token is needed.

                    **How it works**
                    1. The `purpose` decides the channel: `EMAIL_*` sends an email, `SMS_*` sends a text message.
                    2. `mobileOrEmailRequest` must match the channel: an email, or a phone number like `+201001234567`.
                    3. The code is stored for **1 minute** and can only be used once.
                    4. Requesting a new code replaces the previous one for the same purpose and recipient.

                    **Rate limit:** 3 requests per 60 seconds per IP address.
                    """)
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "The code was sent.",
                    headers = {
                            @Header(name = "X-RateLimiter-Limit", description = "Maximum requests allowed in the window.",
                                    schema = @Schema(type = "integer", example = "3")),
                            @Header(name = "X-RateLimiter-Remaining", description = "Requests left in the current window.",
                                    schema = @Schema(type = "integer", example = "2"))
                    },
                    content = @Content(
                            mediaType = "text/plain",
                            schema = @Schema(type = "string"),
                            examples = @ExampleObject(value = "The verification code has been sent successfully."))),
            @ApiResponse(
                    responseCode = "400",
                    description = "The body is invalid, or the value does not match the purpose. Nothing was sent.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ValidationErrorResponseDto.class),
                            examples = {
                                    @ExampleObject(name = "Missing field", value = """
                                            {
                                              "errorCode": 400,
                                              "message": "The request has invalid fields, please correct them and try again.",
                                              "errors": [ { "field": "purpose", "message": "The purpose is required." } ]
                                            }"""),
                                    @ExampleObject(name = "Value does not match purpose", value = """
                                            { "errorCode": 400, "message": "The value must be a phone number like +201001234567 for this purpose." }""")
                            })),
            @ApiResponse(
                    responseCode = "429",
                    description = "Too many requests from this client. Wait and try again.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDto.class),
                            examples = @ExampleObject(value = "{ \"errorCode\": 429, \"message\": \"Too many requests, please try again later.\" }"))),
            @ApiResponse(
                    responseCode = "502",
                    description = "The email or SMS provider failed. Try again later.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDto.class),
                            examples = @ExampleObject(value = "{ \"errorCode\": 502, \"message\": \"The verification code could not be sent by sms, try again later.\" }")))
    })
    public ResponseEntity<String> getVerificationCode(@Valid @RequestBody RequestOtpDto requestOtpDto)
    {
        iOtp.sendVerificationCode(requestOtpDto, false);
        return new ResponseEntity<>("The verification code has been sent successfully.", HttpStatus.OK);
    }

    @PostMapping("/otp/resendCode")
    @RateLimiter(maxRequests = 3, windowSeconds = 30)
    @Operation(operationId = "resendVerificationCode", summary = "Resend a verification code",
            description = """
                Sends a **new** code to the same recipient and purpose. The old code stops working. \
                Only allowed while an earlier code is still valid (5 minutes), and **60 seconds** after the last request.""")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "A new code was sent.",
                    content = @Content(mediaType = "text/plain", examples = @ExampleObject(value = "The verification code has been resent successfully."))),
            @ApiResponse(responseCode = "400", description = "Invalid body, or no earlier code exists to resend.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ValidationErrorResponseDto.class))),
            @ApiResponse(responseCode = "429", description = "Too many requests, or less than 60 seconds since the last code.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
            @ApiResponse(responseCode = "502", description = "The email or SMS provider failed.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class)))
    })
    public ResponseEntity<String> resendVerificationCode(@Valid @RequestBody RequestOtpDto requestOtpDto)
    {
        iOtp.sendVerificationCode(requestOtpDto, true);
        return new ResponseEntity<>("The verification code has been resent successfully.", HttpStatus.OK);
    }

    @PostMapping("/otp/verifyAccount")
    @RateLimiter(maxRequests = 3, windowSeconds = 30)
    public ResponseEntity<String> verifyUserAccount(@Valid @RequestBody VerifyCodeDto verifyCodeDto) {
        iUsers.verifyAccount(verifyCodeDto);
        return ResponseEntity.ok("The code has been verified successfully.");
    }

    @PostMapping("/otp/code")
    @RateLimiter(maxRequests = 3, windowSeconds = 60)
    public ResponseEntity<Boolean> checkUserCode(@Valid @RequestBody VerifyCodeDto verifyCodeDto)
    {
        iUsers.verifyResetPasswordCode(verifyCodeDto);
        return new ResponseEntity<>(true, HttpStatus.OK);
    }
}
