package com.wajba.api.users.dto.usersDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
@Schema(description = "Registration request. It groups the credentials, the profile and the delivery address; all three parts are required.")
public record UserRequestDto
        (
                @NotNull(message = "The credentials are required.")
                @Valid
                @Schema(description = "Email and password of the account.")
                UserCredentialsDto userCredentialsDto,

                @NotNull(message = "The profile is required.")
                @Valid
                @Schema(description = "Username and phone number.")
                UserProfileDto userProfileDto,

                @NotNull(message = "The address is required.")
                @Valid
                @Schema(description = "Delivery address.")
                UserAddressDto userAddressDto
        )
{
}