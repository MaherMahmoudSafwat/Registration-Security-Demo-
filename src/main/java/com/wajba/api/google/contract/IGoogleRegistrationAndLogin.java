package com.wajba.api.google.contract;

import com.wajba.api.google.dto.GoogleRegistrationDto;
import com.wajba.api.users.dto.authenticationDto.AuthenticationResponseDto;

import java.util.Optional;

public interface IGoogleRegistrationAndLogin
{
    String createSignupToken(String email, String googleSubject);

    AuthenticationResponseDto completeUserRegistration(GoogleRegistrationDto googleRegistrationDto);

    Optional<AuthenticationResponseDto> loginByGoogle(String googleSubject);
}