package com.wajba.api.users.service;

import com.wajba.api.google.repository.GoogleRepository;
import com.wajba.api.jwt.dto.ClaimsDto;
import com.wajba.api.jwt.enums.TokenType;
import com.wajba.api.jwt.jwtService.JwtService;
import com.wajba.api.otp.dto.VerifyCodeDto;
import com.wajba.api.otp.enums.OtpPurpose;
import com.wajba.api.otp.otpService.OtpService;
import com.wajba.api.profile.dto.UserUpdatedDataRequestDto;
import com.wajba.api.token.contract.ITokenBlacklistService;
import com.wajba.api.users.cache.UserTypeCache;
import com.wajba.api.users.contract.IUsers;
import com.wajba.api.users.dto.authenticationDto.AuthenticationRequestDto;
import com.wajba.api.users.dto.authenticationDto.AuthenticationResponseDto;
import com.wajba.api.users.dto.usersDto.ResetUserPasswordDto;
import com.wajba.api.users.dto.usersDto.UserRequestDto;
import com.wajba.api.users.model.*;
import com.wajba.shared.exception.AccountNotVerifiedException;
import com.wajba.shared.exception.DuplicateResourceException;
import com.wajba.shared.exception.ResourceNotFoundException;
import com.wajba.shared.exception.ValidationException;
import com.wajba.api.users.mapper.UsersMapper;
import com.wajba.api.users.repository.*;
import io.jsonwebtoken.JwtException;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class UsersService implements IUsers {
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final UserRepository userRepository;
    private final UserTypeCache userTypeCache;
    private final PasswordRepository passwordRepository;
    private final UserProfileRepository userProfileRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final OtpService otpService;
    private final GoogleRepository googleRepository;
    private final ITokenBlacklistService iTokenBlacklistService;

    public UsersService
            (
                    BCryptPasswordEncoder bCryptPasswordEncoder,
                    UserRepository userRepository,
                    PasswordRepository passwordRepository,
                    UserProfileRepository userProfileRepository,
                    UserTypeCache userTypeCache,
                    AuthenticationManager authenticationManager,
                    JwtService jwtService,
                    OtpService otpService,
                    GoogleRepository googleRepository,
                    ITokenBlacklistService iTokenBlacklistService
            ) {
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.userRepository = userRepository;
        this.passwordRepository = passwordRepository;
        this.userProfileRepository = userProfileRepository;
        this.userTypeCache = userTypeCache;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.otpService = otpService;
        this.googleRepository = googleRepository;
        this.iTokenBlacklistService = iTokenBlacklistService;
    }

    @Override
    @Transactional
    public void verifyAccount(VerifyCodeDto verifyCodeDto) {
        // 1. Verify the code
        requireVerificationPurpose(verifyCodeDto.purpose());
        // 3. Consume the code
        otpService.consume(verifyCodeDto);
    }

    @Override
    public void checkExistingUser(UserRequestDto userRequestDto)
    {
        // Step 1: both password fields must match (field rules were already checked by @Valid in the controller).
        if (!userRequestDto.userCredentialsDto().password().equals(userRequestDto.userCredentialsDto().confirmPassword())) {
            throw new ValidationException("The password and confirm password don't match, please try again.");
        }

        // Step 2: friendly duplicate checks, so the client gets a clear 409 message.
        // The database unique indexes remain the real guarantee when two requests arrive at the same time.
        if (userRepository.existsByEmail(userRequestDto.userCredentialsDto().email())) {
            throw new DuplicateResourceException("The email already exists.");
        }
        if (userProfileRepository.existsByUsername(userRequestDto.userProfileDto().username())) {
            throw new DuplicateResourceException("The username already exists.");
        }
        if (userRepository.existsByPhoneNumber(userRequestDto.userCredentialsDto().phoneNumber()))
        {
            throw new DuplicateResourceException("The phone number already exists.");
        }
    }
    /**
     * Registers a new CUSTOMER account. Runs in ONE transaction: if any step fails, nothing is saved.
     *
     * <p>Tables written: {@code users}, {@code user_address}, {@code user_profile}, {@code passwords}.
     * The new user starts with {@code isVerified = false} and cannot log in until the OTP flow verifies them.</p>
     */
    @Override
    @Transactional
    public void register(UserRequestDto userRequestDto) {
        // Step 1: the role is fixed to CUSTOMER here. The client has no way to choose it,
        // so nobody can register as ADMIN through this endpoint.
        UserType userType = userTypeCache.getCustomerType();

        // Step 2: hash the password (BCrypt, cost 12). Only the hash is ever stored.
        String passwordHash = bCryptPasswordEncoder.encode(userRequestDto.userCredentialsDto().password());

        // Step 3: build the entities. The profile also carries the address (saved together, see UserProfile).
        User user = UsersMapper.toEntityUserDto(userRequestDto, userType);
        UserProfile userProfile = UsersMapper.toEntityUserProfileDto(user, userRequestDto);
        Password password = UsersMapper.toEntityPasswordDto(user, passwordHash);
        if
        (
                passwordHash.equals(userRequestDto.userCredentialsDto().password())
        ) {
            throw new RuntimeException("An error occurred, please register again.");
        }
        // Step 4: save. The user goes first because the profile and the password point to it.
        // Rows are actually written when the transaction commits; a violated unique index
        // (for example a duplicate phone number) is turned into a 409 by GlobalHandlerException.
        userRepository.save(user);
        userProfileRepository.save(userProfile);
        passwordRepository.save(password);
    }
    @Override
    public AuthenticationResponseDto login(AuthenticationRequestDto authenticationRequestDto) {
        Authentication authentication = authenticationManager.authenticate
                (
                        new UsernamePasswordAuthenticationToken
                                (
                                        authenticationRequestDto.email(),
                                        authenticationRequestDto.password()
                                )
                );

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        if(userPrincipal != null)
        {
            if (!userPrincipal.getEnabled()) {
                throw new AccountNotVerifiedException("The account is not verified, verify it before logging in.");
            }
            return new AuthenticationResponseDto
                    (
                            jwtService.generateToken(userPrincipal.getId(), (userPrincipal.getUserRole().name()), TokenType.ACCESS_TOKEN),
                            jwtService.generateToken(userPrincipal.getId(), (userPrincipal.getUserRole().name()), TokenType.REFRESH_TOKEN)
                    );
        }
        throw new BadCredentialsException("Invalid user name or password.");
    }

    @Override
    public AuthenticationResponseDto refreshToken(String refreshToken)
    {
        final String SESSION_ENDED = "The session has expired, please log in again.";

        // 1. No cookie at all -> the session is over.
        if (refreshToken == null || refreshToken.isBlank())
        {
            throw new BadCredentialsException(SESSION_ENDED);
        }

        // 2. Read the token. An expired, fake or damaged token throws here -> log in again.
        ClaimsDto claims;
        try
        {
            claims = jwtService.extractAllClaims(refreshToken);
        }
        catch (JwtException | IllegalArgumentException e)
        {
            throw new BadCredentialsException(SESSION_ENDED);
        }

        // 3. It must really be a refresh token (an access token must not work here).
        if (!TokenType.REFRESH_TOKEN.name().equals(claims.tokenType()))
        {
            throw new BadCredentialsException(SESSION_ENDED);
        }

        // 4. "Log out everywhere" or a password change happened after this token was issued.
        if (iTokenBlacklistService.isRevoked(claims.userId(), claims.issuedAt()))
        {
            throw new BadCredentialsException(SESSION_ENDED);
        }

        // 5. ROTATION: this token may be used only once. A second use (or a logged-out token) fails.
        if (!iTokenBlacklistService.markUsedOnce(claims.jti(), claims.expiredAt()))
        {
            throw new BadCredentialsException(SESSION_ENDED);
        }

        // 6. The user must still exist and be verified. We also read the current role from the database.
        User user = userRepository.findWithUserTypeById(claims.userId())
                .orElseThrow(() -> new BadCredentialsException(SESSION_ENDED));
        if (!Boolean.TRUE.equals(user.getIsVerified()))
        {
            throw new AccountNotVerifiedException("The account is not verified, verify it before logging in.");
        }

        // 7. Issue a brand-new pair.
        String role = user.getUserType().getTypeName().name();
        return new AuthenticationResponseDto
                (
                        jwtService.generateToken(user.getId(), role, TokenType.ACCESS_TOKEN),
                        jwtService.generateToken(user.getId(), role, TokenType.REFRESH_TOKEN)
                );
    }

    @Override
    public void registerNewAdmin(UserRequestDto userRequestDto)
    {
        if(!userRequestDto.userCredentialsDto().password().equals(userRequestDto.userCredentialsDto().confirmPassword()))
        {
            throw new ValidationException("The password and the confirm don't match, try again.");
        }
        if(userRepository.existsByEmail(userRequestDto.userCredentialsDto().email()))
        {
            throw new DuplicateResourceException("The email already exists.");
        }
        UserType userType = userTypeCache.getAdminType();
        String passwordHash = bCryptPasswordEncoder.encode(userRequestDto.userCredentialsDto().password());
        User user = UsersMapper.toEntityUserDto(userRequestDto, userType);
        Password password = UsersMapper.toEntityPasswordDto(user, passwordHash);
        if
        (
                passwordHash.equals(userRequestDto.userCredentialsDto().password())
        ) {
            throw new RuntimeException("An error occurred, please register again.");
        }
        userRepository.save(user);
        passwordRepository.save(password);
    }

    @Override
    public void updateAdmin(Long id, UserUpdatedDataRequestDto userUpdatedDataRequestDto)
    {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User id " + id + " not found."));
        handleUpdatedUserData(user, userUpdatedDataRequestDto);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void verifyResetPasswordCode(VerifyCodeDto verifyCodeDto)
    {
        requireResetPurpose(verifyCodeDto.purpose());
        otpService.verifyUserAccountAndPasswords(verifyCodeDto);
    }

    private void requireVerificationPurpose(OtpPurpose purpose)
    {
        if(purpose != OtpPurpose.EMAIL_VERIFICATION && purpose != OtpPurpose.SMS_VERIFICATION)
        {
            throw new ValidationException("This code is not for a password reset.");
        }
    }

    private void requireResetPurpose(OtpPurpose purpose)
    {
        if(purpose != OtpPurpose.EMAIL_RESET_PASSWORD && purpose != OtpPurpose.SMS_RESET_PASSWORD)
        {
            throw new ValidationException("This code is not for a password reset.");
        }
    }

    @Override
    @Transactional
    public void resetPassword(ResetUserPasswordDto resetUserPasswordDto)
    {
        VerifyCodeDto verifyCodeDto = VerifyCodeDto.builder()
                .purpose(resetUserPasswordDto.otpPurpose())
                .emailOrPhoneNumber(resetUserPasswordDto.emailOrMobile())
                .code(resetUserPasswordDto.code())
                .build();

        verifyResetPasswordCode(verifyCodeDto);

        if((resetUserPasswordDto.newPassword()!=null && !resetUserPasswordDto.newPassword().isEmpty())
            && (resetUserPasswordDto.confirmPassword()!=null && !resetUserPasswordDto.confirmPassword().isEmpty())
            && (resetUserPasswordDto.newPassword().equals(resetUserPasswordDto.confirmPassword())))
        {
            User user = null;
            if(resetUserPasswordDto.otpPurpose().equals(OtpPurpose.EMAIL_RESET_PASSWORD))
            {
                user = userRepository.findByEmail(resetUserPasswordDto.emailOrMobile().toLowerCase(Locale.ROOT))
                        .orElseThrow(() -> new ResourceNotFoundException("User not found."));
            }
            else if(resetUserPasswordDto.otpPurpose().equals(OtpPurpose.SMS_RESET_PASSWORD))
            {
                user = userRepository.findByPhoneNumber(resetUserPasswordDto.emailOrMobile())
                        .orElseThrow(() -> new ResourceNotFoundException("User not found."));
            }

            if(user !=null)
            {
                if(googleRepository.existsByUserId(user.getId()))
                {
                    throw new ValidationException(
                            "This account signs in with Google and has no password, so it can't be reset. Please use \"Sign in with Google\".");
                }

                Password password = passwordRepository.findByUserId(user.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("User not found."));
                password.setPasswordHash(bCryptPasswordEncoder.encode(resetUserPasswordDto.newPassword()));
                passwordRepository.save(password);
                otpService.consume(verifyCodeDto);
            }
        }
        else
        {
            throw new ValidationException("Passwords and the confirm don't match, try again.");
        }
    }

    private void handleUpdatedUserData(User user, UserUpdatedDataRequestDto userUpdatedDataRequestDto)
    {
        if(user != null)
        {
            if (userUpdatedDataRequestDto.email() != null && !userUpdatedDataRequestDto.email().isEmpty()) {
                user.setEmail(userUpdatedDataRequestDto.email());
            }
            if (userUpdatedDataRequestDto.phoneNumber() != null && !userUpdatedDataRequestDto.phoneNumber().isEmpty()) {
                user.setPhoneNumber(userUpdatedDataRequestDto.phoneNumber());
            }
        }
    }
}
