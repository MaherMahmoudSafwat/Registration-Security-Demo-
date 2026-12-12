package com.wajba.shared.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "One invalid field of a request.")
public record FieldErrorDto
        (
                @Schema(description = "Path of the invalid field inside the request body.", example = "userCredentialsDto.email")
                String field,
                @Schema(description = "What is wrong with that field.", example = "The email is required.")
                String message
        )
{
}