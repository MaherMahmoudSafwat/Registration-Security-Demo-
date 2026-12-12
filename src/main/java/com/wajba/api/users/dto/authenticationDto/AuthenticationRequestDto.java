package com.wajba.api.users.dto.authenticationDto;

import lombok.Builder;

@Builder
public record AuthenticationRequestDto
        (
                String email,
                String password
        )
{
}
