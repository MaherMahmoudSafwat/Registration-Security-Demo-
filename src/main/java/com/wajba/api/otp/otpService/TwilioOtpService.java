package com.wajba.api.otp.otpService;

import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import com.wajba.api.otp.contract.IVerificationCode;
import com.wajba.api.otp.enums.OtpPurpose;
import com.wajba.api.otp.enums.OtpType;
import com.wajba.api.users.repository.UserRepository;
import com.wajba.configuration.otp.OtpConfiguration;
import com.wajba.shared.exception.ResourceNotFoundException;
import com.wajba.shared.exception.ValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TwilioOtpService implements IVerificationCode
{
    @Value("${twilio.messaging-service-sid}")
    private String messagingServiceSid;
    private final OtpConfiguration otpConfiguration;
    private final UserRepository userRepository;

    public TwilioOtpService(OtpConfiguration otpConfiguration, UserRepository userRepository)
    {
        this.otpConfiguration = otpConfiguration;
        this.userRepository = userRepository;
    }
    @Override
    public void sendVerificationCode(String phoneNumber, String text)
    {
        Message.creator(new PhoneNumber(phoneNumber), messagingServiceSid, text).create();
    }

    @Override
    public void verifyUserAccountByRecipient(String phoneNumber, String code)
    {
        int rowsAffected = userRepository.markPhoneVerified(phoneNumber.toLowerCase().trim());
        if(rowsAffected == 0)
        {
            throw new ResourceNotFoundException("An error occurred and the user could not be verified , try again later.");
        }
    }
}
