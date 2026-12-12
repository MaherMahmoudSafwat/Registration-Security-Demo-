package com.wajba.api.users.dto.usersDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
@Schema(description = "Delivery address saved with the account. Orders are delivered here.")
public record UserAddressDto
        (
                @NotBlank(message = "The address line is required.")
                @Size(max = 255, message = "The address line must be at most 255 characters.")
                @Schema(description = "Full address line as the customer would write it.", example = "12 Nile Street")
                String addressLine,
                @NotBlank(message = "The street is required.")
                @Size(max = 100, message = "The street must be at most 100 characters.")
                @Schema(description = "Street name.", example = "Nile St")
                String street,
                @NotBlank(message = "The district is required.")
                @Size(max = 100, message = "The district must be at most 100 characters.")
                @Schema(description = "District or neighbourhood.", example = "Zamalek")
                String district,
                @Size(max = 20, message = "The flat must be at most 20 characters.")
                @Schema(description = "Flat or apartment number. Optional (leave it out for a house).", example = "4B", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
                String flat,
                @NotBlank(message = "The house number is required.")
                @Size(max = 20, message = "The house number must be at most 20 characters.")
                @Schema(description = "House or building number.", example = "12")
                String houseNumber
        )
{
}