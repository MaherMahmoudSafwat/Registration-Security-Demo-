package com.wajba.api.profile.dto;

public record UserUpdatedDataRequestDto
        (
                String username,
                String email,
                String phoneNumber,
                String addressLine,
                String district,
                String flat,
                String street,
                String houseNumber
        )
{
}

