package com.wajba.api.users.mapper;

import com.wajba.api.users.dto.usersDto.UserAddressDto;
import com.wajba.api.users.dto.usersDto.UserRequestDto;
import com.wajba.api.users.model.*;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 * Converts request DTOs into JPA entities. Pure functions with no database access and no business rules,
 * so they are easy to read and test.
 */
public class UsersMapper
{
    /** Builds the delivery address. It is not saved directly: UserProfile cascades the save to it. */
    public static UserAddress toEntityUserAddressDto(UserAddressDto userAddressDto)
    {
        return UserAddress.builder()
                .street(userAddressDto.street())
                .addressLine(userAddressDto.addressLine())
                .district(userAddressDto.district())
                .houseNumber(userAddressDto.houseNumber())
                .flat(userAddressDto.flat())
                .build();
    }

    /** Builds the profile for a new user: zero loyalty points, linked to the user and to the address. */
    public static UserProfile toEntityUserProfileDto(User user, UserRequestDto userRequestDto)
    {
        return UserProfile.builder()
                .username(userRequestDto.userProfileDto().username())
                .loyaltyPoints(0)
                .user(user)
                .address(toEntityUserAddressDto(userRequestDto.userAddressDto()))
                .build();
    }

    /** Builds the password row. {@code passwordHash} must already be BCrypt-hashed, never plain text. */
    public static Password toEntityPasswordDto(User user, String passwordHash)
    {
        return Password.builder()
                .passwordHash(passwordHash)
                .user(user)
                .build();
    }

    /** Builds the user row: always unverified at creation, with the role chosen by the service. */
    public static User toEntityUserDto(UserRequestDto userRequestDto, UserType userType)
    {
        return User.builder()
                .email(userRequestDto.userCredentialsDto().email())
                .createdAt(Instant.now())
                .isVerified(true)
                .phoneNumber(userRequestDto.userCredentialsDto().phoneNumber())
                .userType(userType)
                .build();
    }
}