package com.wajba.shared.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Error returned by the API when a request fails.")
public record ErrorResponseDto
        (
                @Schema(description = "HTTP status code of the error, repeated in the body for convenience.", example = "409")
                Short errorCode,
                @Schema(description = "Human-readable explanation that can be shown to the user.", example = "The email already exists.")
                String message
        )
{
}