package com.wajba.api.otp.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = """
        Why the code is requested. The purpose also decides the channel: \
        `EMAIL_*` sends an email, `SMS_*` sends a text message.""")

public enum OtpPurpose
{
    EMAIL_VERIFICATION,
    SMS_VERIFICATION,
    EMAIL_RESET_PASSWORD,
    SMS_RESET_PASSWORD
}
