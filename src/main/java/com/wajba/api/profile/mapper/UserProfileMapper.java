package com.wajba.api.profile.mapper;

import com.wajba.api.profile.dto.UserProfileResponseDto;
import com.wajba.api.users.model.User;
import com.wajba.api.users.model.UserAddress;
import com.wajba.api.users.model.UserProfile;

public class UserProfileMapper
{
    public static UserProfileResponseDto toResponseDto(UserProfile userProfile)
    {
        User user = userProfile.getUser();
        UserAddress address = userProfile.getAddress();

        return UserProfileResponseDto.builder()
                .username(userProfile.getUsername())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .loyaltyPoints(userProfile.getLoyaltyPoints())
                .street(address.getStreet())
                .addressLine(address.getAddressLine())
                .flat(address.getFlat())
                .houseNumber(address.getHouseNumber())
                .district(address.getDistrict())
                .build();
    }
}
