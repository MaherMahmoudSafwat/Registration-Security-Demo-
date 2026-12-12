package com.wajba.api.users.service;

import com.wajba.api.users.model.Password;
import com.wajba.api.users.model.User;
import com.wajba.api.users.repository.PasswordRepository;
import com.wajba.api.users.repository.UserRepository;
import com.wajba.api.users.model.UserPrincipal;
import com.wajba.shared.exception.ResourceNotFoundException;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WajbaUsersDetailService implements UserDetailsService
{

    private final UserRepository userRepository;

    private final PasswordRepository passwordRepository;

    public WajbaUsersDetailService(UserRepository userRepository, PasswordRepository passwordRepository)
    {
        this.userRepository = userRepository;
        this.passwordRepository = passwordRepository;
    }

    //To check password through login.
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(@NonNull String email) throws UsernameNotFoundException
    {
        Password password = passwordRepository.findByUserEmail(email)
                .orElseThrow
                        (
                                () -> new UsernameNotFoundException("The user email is not found.")
                        );
        return  UserPrincipal.from(password, password.getUser().getUserType().getTypeName());
    }

    //To check the jwt
    @Transactional(readOnly = true)
    public UserDetails loadUserByUserId(Long id) throws UsernameNotFoundException
    {
        return userRepository.findWithUserTypeById(id)
                .map(user -> UserPrincipal.from(user, user.getUserType().getTypeName()))
                .orElseThrow(() -> new ResourceNotFoundException("The user id is not found."));
    }
}

