package com.wajba.api.otp.otpService;

import com.wajba.api.otp.contract.IVerificationCode;
import com.wajba.api.otp.dto.RequestOtpDto;
import com.wajba.api.otp.dto.VerifyCodeDto;
import com.wajba.api.otp.enums.OtpPurpose;
import com.wajba.api.otp.validation.Validation;
import com.wajba.api.otp.contract.IOtp;
import com.wajba.api.otp.enums.OtpType;
import com.wajba.configuration.otp.OtpConfiguration;
import com.wajba.shared.exception.OtpDeliveryException;
import com.wajba.shared.exception.RateLimiterExceededException;
import com.wajba.shared.exception.ValidationException;
import com.wajba.shared.utility.Utility;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/*
This class acts as routing as it send the request after validation to the right place
for email to get verification code by email for example
or for sms to get verification code by phone number
 */
@Slf4j
@Service
public class OtpService implements IOtp
{
    private final IVerificationCode emailVerificationCode;
    private final IVerificationCode smsVerificationCode;
    private final OtpConfiguration otpConfiguration;

    public OtpService
            (
                    @Qualifier("emailOtpService") IVerificationCode emailVerificationCode,
                    @Qualifier("twilioOtpService") IVerificationCode smsVerificationCode,
                    OtpConfiguration otpConfiguration
            )
    {
        this.emailVerificationCode = emailVerificationCode;
        this.smsVerificationCode = smsVerificationCode;
        this.otpConfiguration = otpConfiguration;
    }


    @Override
    public String verifyUserAccountAndPasswords(VerifyCodeDto verifyCodeDto) {
        OtpType channel = channelFor(verifyCodeDto.purpose());
        String recipient = Validation.normalizeRecipient(verifyCodeDto.emailOrPhoneNumber(), channel);
        String purposeName = verifyCodeDto.purpose().name();

        if (!otpConfiguration.isCodeEqual(recipient, channel, purposeName, verifyCodeDto.code())) {
            throw new ValidationException("The code you entered is invalid.");
        }

        return recipient;
    }

    @Override
    public void sendVerificationCode(RequestOtpDto requestOtpDto, Boolean resendCode)
    {
        OtpType otpType = channelFor(requestOtpDto.purpose());
        String recipient = Validation.normalizeRecipient(requestOtpDto.mobileOrEmailRequest(), otpType);
        String purposeName = requestOtpDto.purpose().name();

        if(otpType!=null)
        {
            if (resendCode)
            {
                if (otpConfiguration.isCooldownActive(recipient, otpType, purposeName)) {
                    throw new RateLimiterExceededException(
                            "Please wait before requesting a new code.");
                }
            }

            String code = Utility.generateSixDigitsCode();
            try
            {
                otpConfiguration.storeOtpInsideRedis(recipient, code, otpType, purposeName);
                otpConfiguration.tryStartCooldown(recipient, otpType, purposeName);
                dispatch(otpType, recipient, code);
            }
            catch (Exception ex)
            {
                otpConfiguration.deleteOtpStoredInsideRedis(recipient, otpType, purposeName);
                otpConfiguration.clearCooldown(recipient, otpType, purposeName);
                log.error("OTP delivery failed (channel={}, purpose={})", otpType, purposeName, ex);
                throw new OtpDeliveryException(
                        "The verification code could not be sent by "
                                + (otpType == OtpType.EMAIL ? "email" : "sms") + ". Try again.");
            }
        }
    }

    @Override
    public void consume(VerifyCodeDto verifyCodeDto)
    {
        OtpType channel = channelFor(verifyCodeDto.purpose());
        String recipient = Validation.normalizeRecipient(verifyCodeDto.emailOrPhoneNumber(), channel);
        otpConfiguration.deleteOtpStoredInsideRedis(recipient, channel, verifyCodeDto.purpose().name());
    }

    private void dispatch(OtpType channel, String recipient, String code) {
        if (channel == OtpType.EMAIL) {
            emailVerificationCode.sendVerificationCode(recipient, code);
        } else {
            smsVerificationCode.sendVerificationCode(recipient, code);
        }
    }

    private OtpType channelFor(OtpPurpose purpose)
    {
        return switch (purpose)
        {
            case EMAIL_VERIFICATION, EMAIL_RESET_PASSWORD -> OtpType.EMAIL;
            case SMS_VERIFICATION, SMS_RESET_PASSWORD     -> OtpType.SMS;
        };
    }
}