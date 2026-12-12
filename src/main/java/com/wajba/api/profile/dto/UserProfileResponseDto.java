package com.wajba.api.profile.dto;

import lombok.Builder;

@Builder
public record UserProfileResponseDto
        (
                String username,
                String email,
                String phoneNumber,
                Integer loyaltyPoints,
                String addressLine,
                String district,
                String street,
                String houseNumber,
                String flat
        )
{
}
