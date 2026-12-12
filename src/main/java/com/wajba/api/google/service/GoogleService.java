package com.wajba.api.google.service;

import com.wajba.api.google.contract.IGoogleRegistrationAndLogin;
import com.wajba.api.google.dto.GoogleRegistrationDto;
import com.wajba.api.google.model.GoogleUsers;
import com.wajba.api.google.repository.GoogleRepository;
import com.wajba.api.jwt.enums.TokenType;
import com.wajba.api.jwt.jwtService.JwtService;
import com.wajba.api.users.cache.UserTypeCache;
import com.wajba.api.users.dto.authenticationDto.AuthenticationResponseDto;
import com.wajba.api.users.enums.UserRole;
import com.wajba.api.users.mapper.UsersMapper;
import com.wajba.api.users.model.User;
import com.wajba.api.users.model.UserProfile;
import com.wajba.api.users.repository.UserProfileRepository;
import com.wajba.api.users.repository.UserRepository;
import com.wajba.shared.exception.DuplicateResourceException;
import com.wajba.shared.exception.ValidationException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Service
public class GoogleService implements IGoogleRegistrationAndLogin
{
    private static final Duration TTL = Duration.ofMinutes(10);
    private static final String KEY_PREFIX = "google-signup:";

    private final StringRedisTemplate stringRedisTemplate;
    private final GoogleRepository googleRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserTypeCache userTypeCache;
    private final JwtService jwtService;

    public GoogleService
            (
                    StringRedisTemplate stringRedisTemplate,
                    GoogleRepository googleRepository,
                    UserRepository userRepository,
                    UserProfileRepository userProfileRepository,
                    UserTypeCache userTypeCache,
                    JwtService jwtService
            )
    {
        this.stringRedisTemplate = stringRedisTemplate;
        this.googleRepository = googleRepository;
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.userTypeCache = userTypeCache;
        this.jwtService = jwtService;
    }

    @Override
    public String createSignupToken(String email, String googleSubject)
    {
        String token = UUID.randomUUID().toString();
        stringRedisTemplate.opsForValue().set(KEY_PREFIX + token, googleSubject + "\n" + email, TTL);
        return token;
    }

    @Override
    @Transactional
    public AuthenticationResponseDto completeUserRegistration(GoogleRegistrationDto dto)
    {
        String key = KEY_PREFIX + dto.token();

        // 1. Read the token from Redis. We do NOT delete it yet, so if the user typed a
        //    username that is already taken, they can fix the form and try again.
        String saved = stringRedisTemplate.opsForValue().get(key);
        if (saved == null)
        {
            throw new ValidationException("The signup session expired, please sign in with Google again.");
        }
        String[] parts = saved.split("\n", 2);
        String googleSubject = parts[0];
        String email = parts[1];

        // 2. Friendly errors before touching the database.
        if (userRepository.existsByEmail(email))
        {
            throw new DuplicateResourceException("The email already exists.");
        }
        if (userProfileRepository.existsByUsername(dto.userProfileDto().username()))
        {
            throw new DuplicateResourceException("The username already exists.");
        }
        if (userRepository.existsByPhoneNumber(dto.phoneNumber()))
        {
            throw new DuplicateResourceException("The phone number already exists.");
        }

        // 3. Create the account. Google already verified the email, so isVerified = true.
        //    There is no password row: this account signs in only through Google.
        User user = User.builder()
                .email(email)
                .isVerified(true)
                .phoneNumber(dto.phoneNumber())
                .userType(userTypeCache.getCustomerType())
                .build();
        userRepository.save(user);

        UserProfile userProfile = UserProfile.builder()
                .username(dto.userProfileDto().username())
                .loyaltyPoints(0)
                .user(user)
                .address(UsersMapper.toEntityUserAddressDto(dto.userAddressDto()))
                .build();
        userProfileRepository.save(userProfile);

        // 4. Link the Google account to the new user.
        googleRepository.save(GoogleUsers.builder().googleSubject(googleSubject).user(user).build());

        // 5. The token has been used, delete it so it can't be used again.
        stringRedisTemplate.delete(key);

        // 6. Log the new user in straight away.
        return createTokens(user.getId(), UserRole.CUSTOMER.name());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AuthenticationResponseDto> loginByGoogle(String googleSubject)
    {
        return googleRepository.findByGoogleSubject(googleSubject)   // this query also loads user + userType
                .map(googleUser -> createTokens(
                        googleUser.getUser().getId(),
                        googleUser.getUser().getUserType().getTypeName().name()));
    }

    private AuthenticationResponseDto createTokens(Long userId, String role)
    {
        return new AuthenticationResponseDto
                (
                        jwtService.generateToken(userId, role, TokenType.ACCESS_TOKEN),
                        jwtService.generateToken(userId, role, TokenType.REFRESH_TOKEN)
                );
    }
}