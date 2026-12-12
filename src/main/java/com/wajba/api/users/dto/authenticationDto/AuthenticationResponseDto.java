package com.wajba.api.users.dto.authenticationDto;

import lombok.Builder;

@Builder
public record AuthenticationResponseDto
        (
                String accessToken,
                String refreshToken
        )
{
}
