package com.wajba.api.profile.dto;

import lombok.Builder;

@Builder
public record UserPasswordsRequestDto
        (
                String mobileOrEmail,
                String userPassword,
                String rewriteUserPassword,
                String newUserPassword
        )
{
}
