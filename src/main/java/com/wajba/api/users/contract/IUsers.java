package com.wajba.api.users.contract;

import com.wajba.api.otp.dto.VerifyCodeDto;
import com.wajba.api.profile.dto.UserPasswordsRequestDto;
import com.wajba.api.profile.dto.UserUpdatedDataRequestDto;
import com.wajba.api.users.dto.authenticationDto.AuthenticationRequestDto;
import com.wajba.api.users.dto.authenticationDto.AuthenticationResponseDto;
import com.wajba.api.users.dto.usersDto.ResetUserPasswordDto;
import com.wajba.api.users.dto.usersDto.UserRequestDto;
import jakarta.validation.Valid;

public interface IUsers
{
    public void verifyAccount(VerifyCodeDto verifyCodeDto);
    public void checkExistingUser(UserRequestDto userRequestDto);
    public void register(UserRequestDto userRequestDto);
    public AuthenticationResponseDto login(AuthenticationRequestDto authenticationRequestDto);
    public AuthenticationResponseDto refreshToken(String refreshToken);
    public void registerNewAdmin(UserRequestDto userRequestDto);
    public void updateAdmin(Long id, UserUpdatedDataRequestDto userUpdatedDataRequestDto);
    public void verifyResetPasswordCode(VerifyCodeDto verifyCodeDto);
    public void resetPassword(ResetUserPasswordDto resetUserPasswordDto);
}
