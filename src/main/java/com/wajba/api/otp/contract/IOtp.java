package com.wajba.api.otp.contract;

import com.wajba.api.otp.dto.RequestOtpDto;
import com.wajba.api.otp.dto.VerifyCodeDto;

public interface IOtp
{
    public void sendVerificationCode(RequestOtpDto requestOtpDto, Boolean resendCode);
    public String verifyUserAccountAndPasswords(VerifyCodeDto verifyCodeDto);
    public void consume(VerifyCodeDto verifyCodeDto);
}
