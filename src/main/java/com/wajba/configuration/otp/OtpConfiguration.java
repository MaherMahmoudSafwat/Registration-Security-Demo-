package com.wajba.configuration.otp;

import com.wajba.api.otp.enums.OtpType;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;

@Configuration
public class OtpConfiguration
{
    private static final Duration OTP_TTL = Duration.ofMinutes(1);
    private static final String COOLDOWN_PREFIX = "otp-cooldown:";
    private static final Duration RESEND_COOLDOWN = Duration.ofSeconds(60);
    private final StringRedisTemplate stringRedisTemplate;
    public OtpConfiguration(StringRedisTemplate stringRedisTemplate)
    {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    private String key(String mobileOrEmail, OtpType otpType, String purpose)
    {
        return "otp:" + ((otpType == OtpType.EMAIL) ? "email" : "sms") + ":" + mobileOrEmail + ":" + purpose;
    }
    public void storeOtpInsideRedis(String mobileOrEmail, String code, OtpType otpType, String purpose)
    {
        stringRedisTemplate.opsForValue().set(key(mobileOrEmail, otpType, purpose), code, OTP_TTL);
    }

    public void deleteOtpStoredInsideRedis(String mobileOrEmail, OtpType otpType, String purpose)
    {
        stringRedisTemplate.delete(key(mobileOrEmail, otpType, purpose));
    }

    /**
     * Returns true if a cooldown is active for this recipient+purpose.
     */
    public boolean isCooldownActive(String recipient, OtpType channel, String purpose) {
        String key = cooldownKey(recipient, channel, purpose);
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(key));
    }

    /**
     * Atomically starts a cooldown. Returns true if it was created (no existing cooldown).
     * Returns false if a cooldown was already active.
     */
    public void tryStartCooldown(String recipient, OtpType channel, String purpose) {
        String key = cooldownKey(recipient, channel, purpose);
        Boolean created = stringRedisTemplate.opsForValue().setIfAbsent(
                key, "1", RESEND_COOLDOWN);
    }

    private String cooldownKey(String recipient, OtpType channel, String purpose)
    {
        return COOLDOWN_PREFIX + channel.name() + ":" + recipient + ":" + purpose;
    }

    public void clearCooldown(String recipient, OtpType channel, String purpose)
    {
        stringRedisTemplate.delete(cooldownKey(recipient, channel, purpose));
    }

    public Boolean isOtpStoredInsideRedis(String mobileOrEmail, OtpType otpType, String purpose)
    {
        if(!stringRedisTemplate.hasKey(key(mobileOrEmail, otpType, purpose)))
        {
            return false;
        }
        return true;
    }

    public Boolean isCodeEqual(String mobileOrEmail, OtpType otpType, String purpose, String code)
    {
        if(!isOtpStoredInsideRedis(mobileOrEmail, otpType, purpose))
        {
            return false;
        }
        if(!code.equals(stringRedisTemplate.opsForValue().get(key(mobileOrEmail, otpType, purpose))))
        {
            return false;
        }
        return true;
    }
}
