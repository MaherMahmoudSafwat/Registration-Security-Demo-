package com.wajba.api.google.dto;

import com.wajba.api.users.dto.usersDto.UserAddressDto;
import com.wajba.api.users.dto.usersDto.UserProfileDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record GoogleRegistrationDto
        (
                @NotBlank(message = "The signup token is required.")
                String token,

                @NotNull(message = "The profile is required.")
                @Valid
                UserProfileDto userProfileDto,

                @NotBlank(message = "The phone number is required.")
                @Pattern(regexp = "^\\+[1-9]\\d{7,14}$", message = "The phone number must be in international format, like +201001234567.")
                String phoneNumber,

                @NotNull(message = "The address is required.")
                @Valid
                UserAddressDto userAddressDto
        )
{
}