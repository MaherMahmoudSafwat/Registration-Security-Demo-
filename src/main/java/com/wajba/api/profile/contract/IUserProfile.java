package com.wajba.api.profile.contract;

import com.wajba.api.profile.dto.UserPasswordsRequestDto;
import com.wajba.api.profile.dto.UserProfileResponseDto;
import com.wajba.api.profile.dto.UserUpdatedDataRequestDto;

public interface IUserProfile
{
    public UserProfileResponseDto getUserProfile(Long id);
    public void updateUserProfile(Long id, UserUpdatedDataRequestDto userUpdatedDataRequestDto);
    public void changeUserPassword(Long id, UserPasswordsRequestDto userPasswordsRequestDto);
    public void logout(String accessToken, String refreshToken);
    public void logoutAll(Long userId);
}
