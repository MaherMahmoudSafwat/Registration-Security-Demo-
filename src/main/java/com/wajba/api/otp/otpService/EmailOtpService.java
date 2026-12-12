package com.wajba.api.otp.otpService;

import com.wajba.api.otp.contract.IVerificationCode;
import com.wajba.api.otp.enums.OtpPurpose;
import com.wajba.api.otp.enums.OtpType;
import com.wajba.api.users.repository.UserRepository;
import com.wajba.configuration.otp.OtpConfiguration;
import com.wajba.shared.exception.ResourceNotFoundException;
import com.wajba.shared.exception.ValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailOtpService implements IVerificationCode
{
    private final JavaMailSender javaMailSender;
    @Value("${wajba.mail.from-address}")
    private String from;
    private final UserRepository userRepository;

    public EmailOtpService(JavaMailSender javaMailSender, UserRepository userRepository)
    {
        this.javaMailSender = javaMailSender;
        this.userRepository = userRepository;
    }

    @Override
    public void sendVerificationCode(String email, String code)
    {
        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
        simpleMailMessage.setFrom(from);
        simpleMailMessage.setTo(email);
        simpleMailMessage.setSubject("Your wajba verification code ");
        simpleMailMessage.setText("Your wajba verification code is " + code + ", it expires in one minute.");
        javaMailSender.send(simpleMailMessage);
    }

    @Override
    public void verifyUserAccountByRecipient(String email, String code)
    {
        int rowsAffected = userRepository.markEmailVerified(email.toLowerCase().trim());
        if(rowsAffected == 0)
        {
            throw new ResourceNotFoundException("An error occurred and the user could not be verified, try again later.");
        }
    }
}
