package com.wajba.api.users.dto.usersDto;

import com.wajba.api.otp.enums.OtpPurpose;

public record ResetUserPasswordDto
        (
                OtpPurpose otpPurpose,
                String emailOrMobile,
                String newPassword,
                String confirmPassword,
                String code
        )
{
}
