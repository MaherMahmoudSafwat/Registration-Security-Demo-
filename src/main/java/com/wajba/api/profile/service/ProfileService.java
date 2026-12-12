package com.wajba.api.profile.service;

import com.wajba.api.jwt.contract.IJwt;
import com.wajba.api.jwt.dto.ClaimsDto;
import com.wajba.api.jwt.enums.TokenType;
import com.wajba.api.profile.contract.IUserProfile;
import com.wajba.api.profile.dto.UserPasswordsRequestDto;
import com.wajba.api.profile.dto.UserProfileResponseDto;
import com.wajba.api.profile.dto.UserUpdatedDataRequestDto;
import com.wajba.api.profile.mapper.UserProfileMapper;
import com.wajba.api.token.contract.ITokenBlacklistService;
import com.wajba.api.users.model.Password;
import com.wajba.api.users.model.User;
import com.wajba.api.users.model.UserAddress;
import com.wajba.api.users.model.UserProfile;
import com.wajba.api.users.repository.PasswordRepository;
import com.wajba.api.users.repository.UserProfileRepository;
import com.wajba.api.users.repository.UserRepository;
import com.wajba.shared.exception.ResourceNotFoundException;
import com.wajba.shared.exception.ValidationException;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService implements IUserProfile
{

    private final UserRepository userRepository;
    private final PasswordRepository passwordRepository;
    private final UserProfileRepository userProfileRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final ITokenBlacklistService iTokenBlacklistService;
    private final IJwt iJwt;

    public ProfileService(UserRepository userRepository, BCryptPasswordEncoder bCryptPasswordEncoder, ITokenBlacklistService iTokenBlacklistService, IJwt iJwt, UserProfileRepository userProfileRepository, PasswordRepository passwordRepository)
    {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.iTokenBlacklistService = iTokenBlacklistService;
        this.iJwt = iJwt;
        this.passwordRepository = passwordRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponseDto getUserProfile(Long id)
    {
        UserProfile userProfile = userProfileRepository.findByUserId(id).
                orElseThrow(() -> new ResourceNotFoundException("User id " + id + " not found."));

        return UserProfileMapper.toResponseDto(userProfile);
    }

    @Override
    @Transactional
    public void updateUserProfile(Long id, UserUpdatedDataRequestDto userUpdatedDataRequestDto)
    {
        UserProfile userProfile = userProfileRepository.findByUserId(id)
                .orElseThrow(() -> new ResourceNotFoundException("User id " + id + " not found."));
        handleUpdatedUserData(userProfile, userUpdatedDataRequestDto);
        userProfileRepository.save(userProfile);
    }

    @Override
    public void changeUserPassword(Long id, UserPasswordsRequestDto dto)
    {
        if(dto.newUserPassword() == null || !dto.newUserPassword().equals(dto.rewriteUserPassword()))
        {
            throw new ValidationException("The new password and the rewrite don't match.");
        }
        Password password = passwordRepository.findByUserId(id)
                .orElseThrow(() -> new ResourceNotFoundException("User id " + id + " not found."));

        if(dto.userPassword() == null || !bCryptPasswordEncoder.matches(dto.userPassword(), password.getPasswordHash()))
        {
            throw new BadCredentialsException("The current password is wrong.");
        }
        password.setPasswordHash(bCryptPasswordEncoder.encode(dto.newUserPassword()));
        passwordRepository.save(password);
        iTokenBlacklistService.revokeAll(id, iJwt.getTtl(TokenType.REFRESH_TOKEN));   // log out every device
    }

    private void handleUpdatedUserData(UserProfile userProfile, UserUpdatedDataRequestDto userUpdatedDataRequestDto)
    {
        User user = userProfile.getUser();
        UserAddress userAddress = userProfile.getAddress();

        if(user != null)
        {
            if (userUpdatedDataRequestDto.username() != null && !userUpdatedDataRequestDto.username().isEmpty()) {
                userProfile.setUsername(userUpdatedDataRequestDto.username());
            }
            if (userUpdatedDataRequestDto.email() != null && !userUpdatedDataRequestDto.email().isEmpty()) {
                user.setEmail(userUpdatedDataRequestDto.email());
            }
            if (userUpdatedDataRequestDto.phoneNumber() != null && !userUpdatedDataRequestDto.phoneNumber().isEmpty()) {
                user.setPhoneNumber(userUpdatedDataRequestDto.phoneNumber());
            }
        }

        if(userAddress != null)
        {
            if (userUpdatedDataRequestDto.addressLine() != null && !userUpdatedDataRequestDto.addressLine().isEmpty()) {
                userAddress.setAddressLine(userUpdatedDataRequestDto.addressLine());
            }
            if (userUpdatedDataRequestDto.district() != null && !userUpdatedDataRequestDto.district().isEmpty()) {
                userAddress.setDistrict(userUpdatedDataRequestDto.district());
            }
            if (userUpdatedDataRequestDto.houseNumber() != null && !userUpdatedDataRequestDto.houseNumber().isEmpty()) {
                userAddress.setHouseNumber(userUpdatedDataRequestDto.houseNumber());
            }
            if (userUpdatedDataRequestDto.flat() != null && !userUpdatedDataRequestDto.flat().isEmpty()) {
                userAddress.setFlat(userUpdatedDataRequestDto.flat());
            }
            if (userUpdatedDataRequestDto.street() != null && !userUpdatedDataRequestDto.street().isEmpty()) {
                userAddress.setStreet(userUpdatedDataRequestDto.street());
            }
        }
    }

    @Override
    public void logout(String accessToken, String refreshToken)
    {
        revokeToken(accessToken);
        revokeToken(refreshToken);
    }

    private void revokeToken(String token)
    {
        if(token == null)
        {
            return;
        }
        try
        {
            ClaimsDto claimsDto = iJwt.extractAllClaims(token);
            iTokenBlacklistService.blacklist(claimsDto.jti(), claimsDto.expiredAt());
        }
        catch(JwtException | IllegalArgumentException e)
        {
        }
    }

    @Override
    public void logoutAll(Long userId)
    {
        iTokenBlacklistService.revokeAll(userId, iJwt.getTtl(TokenType.REFRESH_TOKEN));
    }
}
