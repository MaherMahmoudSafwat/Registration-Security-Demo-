package com.wajba.api.otp.validation;

import com.wajba.api.otp.enums.OtpType;
import com.wajba.shared.exception.ValidationException;

public final class Validation
{
    public static final String EMAIL_REGEX = "^[A-Za-z0-9]+([._%+-][A-Za-z0-9]+)*@([A-Za-z0-9]([A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,24}$";
    public static final String PHONE_REGEX = "^\\+[1-9]\\d{9,14}$";

    public static String normalizeRecipient(String raw, OtpType channel)
    {
        if (channel == OtpType.EMAIL)
        {
            String email = Validation.normalizeEmail(raw);
            if (!email.matches(Validation.EMAIL_REGEX))
            {
                throw new ValidationException("The email should be valid like name@example.com.");
            }
            return email;
        }
        String phone = Validation.normalizePhoneNumberRequest(raw);
        if (!phone.matches(Validation.PHONE_REGEX))
        {
            throw new ValidationException("The phone number should be in international format, like +201001234567.");
        }
        return phone;
    }

    public static String normalizeEmail(String raw)
    {
        return raw.trim().toLowerCase(java.util.Locale.ROOT);
    }

    public static String normalizePhoneNumberRequest(String phoneNumber)
    {
        return phoneNumber.startsWith("+") ? phoneNumber : "+" + phoneNumber;
    }
}
