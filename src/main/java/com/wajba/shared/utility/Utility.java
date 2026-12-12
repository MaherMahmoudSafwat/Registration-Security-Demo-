package com.wajba.shared.utility;

import java.security.SecureRandom;

public final class Utility
{
    public static String generateSixDigitsCode()
    {
        SecureRandom secureRandom = new SecureRandom();
        Integer number = secureRandom.nextInt(1_000_000);
        return String.format("%06d", number);
    }
}
