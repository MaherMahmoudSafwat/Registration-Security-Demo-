package com.wajba.api.users.dto.usersDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
@Schema(description = "Personal details shown on the account. New accounts start with 0 loyalty points.")
public record UserProfileDto
        (
                @NotBlank(message = "The username is required.")
                @Size(min = 3, max = 30, message = "The username must be between 3 and 30 characters.")
                @Pattern(regexp = "^[A-Za-z0-9_.]+$", message = "The username can only contain letters, digits, underscore and dot.")
                @Schema(description = "Public display name, 3 to 30 characters: letters, digits, underscore and dot. Must be unique.",
                        example = "sara_k")
                String username
        )
{
}
