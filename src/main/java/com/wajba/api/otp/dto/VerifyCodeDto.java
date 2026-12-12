package com.wajba.api.otp.dto;

import com.wajba.api.otp.enums.OtpPurpose;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;

@Builder
public record VerifyCodeDto
        (
                @NotBlank(message = "The code is required.")
                @Pattern(regexp = "^\\d{6}$", message = "The code must be exactly 6 digits.")
                @Schema(description = "The 6-digit code sent to the user.", example = "123456")
                String code,

                @NotNull(message = "The email or phone number is required.")
                @Schema(description = "The email or phone number that received the code.")
                String emailOrPhoneNumber,

                @NotNull(message = "The purpose is required.")
                @Schema(description = "Why the code was requested.", example = "EMAIL_VERIFICATION")
                OtpPurpose purpose
        )
{
}