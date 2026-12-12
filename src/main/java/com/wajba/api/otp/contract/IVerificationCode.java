package com.wajba.api.otp.contract;

public interface IVerificationCode
{
    public void sendVerificationCode(String recipient, String code);
    public void verifyUserAccountByRecipient(String recipient, String code);
}
