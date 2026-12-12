//package com.wajba.api.service;
//
//import com.wajba.api.users.cache.UserTypeCache;
//import com.wajba.api.otp.contract.IOtp;
//import com.wajba.api.users.dto.usersDto.UserAddressDto;
//import com.wajba.api.users.dto.usersDto.UserCredentialsDto;
//import com.wajba.api.users.dto.usersDto.UserProfileDto;
//import com.wajba.api.users.dto.usersDto.UserRequestDto;
//import com.wajba.shared.exception.DuplicateResourceException;
//import com.wajba.shared.exception.ValidationException;
//import com.wajba.api.users.service.UsersService;
//import com.wajba.api.users.repository.*;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.Mockito.verifyNoInteractions;
//import static org.mockito.Mockito.when;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayName("Registration service test")
//public class UserServiceTest
//{
//    @Mock private UserRepository userRepository;
//    @Mock private UserProfileRepository userProfileRepository;
//    @Mock private UserTypeCache userTypeCache;
//    @Mock private BCryptPasswordEncoder bCryptPasswordEncoder;
//    @Mock private UserAddressRepository userAddressRepository;
//    @Mock private UserTypeRepository userTypeRepository;
//    @Mock private PasswordRepository passwordRepository;
//    @Mock private IOtp iOtp;
//
//    @InjectMocks
//    private UsersService usersService;
//
//    private UserRequestDto userRequestDto;
//
//    //-------- User Registration Service Test ------------
//    @BeforeEach
//    void setUp()
//    {
//        userRequestDto = new UserRequestDto
//                (
//                        new UserCredentialsDto("test@gmail.com", "Password123!", "Password123!"),
//                        new UserProfileDto("sara_k", "+201156087297"),
//                        new UserAddressDto("12 Nile Street", "Nile St", "Zamalek", "48", "12")
//                );
//    }
//
//    @Test
//    void register_throwsValidationException_whenPasswordDoNotMatch()
//    {
//        UserRequestDto mismatched = new UserRequestDto
//                (
//                        new UserCredentialsDto("test@gmail.com", "Password123!", "Different456!"),
//                        userRequestDto.userProfileDto(),
//                        userRequestDto.userAddressDto()
//                );
//
//        assertThrows(ValidationException.class, () -> usersService.register(mismatched));
//
//        verifyNoInteractions(userRepository);
//    }
//
//    @Test
//    void register_throwsDuplicationException_whenEmailExists()
//    {
//        when(userRepository.existsByEmail("test@gmail.com")).thenReturn(true);
//
//        assertThrows(DuplicateResourceException.class, () -> usersService.register(userRequestDto));
//    }
//
//    @Test
//    void register_throwsDuplicationException_whenUsernameExists()
//    {
//        when(userProfileRepository.existsByUsername("sara_k")).thenReturn(true);
//
//        assertThrows(DuplicateResourceException.class, () -> usersService.register(userRequestDto));
//    }
//
//}
