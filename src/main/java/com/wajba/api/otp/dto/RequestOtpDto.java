package com.wajba.api.otp.dto;

import com.wajba.api.otp.enums.OtpPurpose;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
@Schema(name = "RequestOtp", description = "Asks the API to send (or resend) a one-time verification code.")
public record RequestOtpDto
        (
                @NotNull(message = "The purpose is required.")
                @Schema(description = "Why the code is needed. Decides whether it is sent by email or SMS.",
                        example = "SMS_VERIFICATION", requiredMode = Schema.RequiredMode.REQUIRED)
                OtpPurpose purpose,

                @Schema(description = """
                        Where to send the code. An email address for `EMAIL_*` purposes, or a phone number in \
                        international format (with `+` and country code, no spaces) for `SMS_*` purposes.""",
                        example = "+201001234567", requiredMode = Schema.RequiredMode.REQUIRED)
                String mobileOrEmailRequest
        )
{
}