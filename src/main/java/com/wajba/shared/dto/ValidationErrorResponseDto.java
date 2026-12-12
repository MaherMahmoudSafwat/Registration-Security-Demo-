package com.wajba.shared.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
@Schema(description = "Error returned when one or more request fields fail validation (HTTP 400). Lists every invalid field, sorted by field name.")
public record ValidationErrorResponseDto
        (
                @Schema(description = "HTTP status code, always 400 for this error.", example = "400")
                Short errorCode,
                @Schema(description = "General explanation.", example = "The request has invalid fields, please correct them and try again.")
                String message,
                @Schema(description = "One entry per invalid field.")
                List<FieldErrorDto> errors
        )
{
}