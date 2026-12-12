package com.wajba.api.google.configuration;

import com.wajba.api.google.contract.IGoogleRegistrationAndLogin;
import com.wajba.api.jwt.jwtService.AuthenticationCookieService;
import com.wajba.api.users.dto.authenticationDto.AuthenticationResponseDto;
import com.wajba.api.users.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;

@Component
public class GoogleOauth2SuccessHandler implements AuthenticationSuccessHandler
{
    private final UserRepository userRepository;
    private final IGoogleRegistrationAndLogin iGoogleRegistrationAndLogin;
    private final AuthenticationCookieService authenticationCookieService;
    private final String frontendUrl;

    public GoogleOauth2SuccessHandler
            (
                    UserRepository userRepository,
                    IGoogleRegistrationAndLogin iGoogleRegistrationAndLogin,
                    AuthenticationCookieService authenticationCookieService,
                    @Value("${wajba.frontend.url}") String frontendUrl
            )
    {
        this.userRepository = userRepository;
        this.iGoogleRegistrationAndLogin = iGoogleRegistrationAndLogin;
        this.authenticationCookieService = authenticationCookieService;
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException
    {
        OidcUser oidcUser = (OidcUser) authentication.getPrincipal();

        // Google must give us a verified email, otherwise we can't trust it.
        if (oidcUser.getEmail() == null || !Boolean.TRUE.equals(oidcUser.getEmailVerified()))
        {
            response.sendRedirect(frontendUrl + "/login?error=email-not-verified");
            return;
        }

        String email = oidcUser.getEmail().trim().toLowerCase(Locale.ROOT);
        String googleSubject = oidcUser.getSubject();

        // Case 1: this Google account is already linked -> log the user in.
        Optional<AuthenticationResponseDto> tokens = iGoogleRegistrationAndLogin.loginByGoogle(googleSubject);
        if (tokens.isPresent())
        {
            response.addHeader(HttpHeaders.SET_COOKIE, authenticationCookieService.access(tokens.get().accessToken()).toString());
            response.addHeader(HttpHeaders.SET_COOKIE, authenticationCookieService.refresh(tokens.get().refreshToken()).toString());
            response.sendRedirect(frontendUrl + "/");      // change to your home page
            return;
        }

        // Case 2: the email already belongs to a normal (password) account.
        if (userRepository.existsByEmail(email))
        {
            response.sendRedirect(frontendUrl + "/login?error=email-already-registered");
            return;
        }

        // Case 3: a brand-new person -> send them to the form that completes the registration.
        String signupToken = iGoogleRegistrationAndLogin.createSignupToken(email, googleSubject);
        response.sendRedirect(frontendUrl + "/complete-registration?token=" + URLEncoder.encode(signupToken, StandardCharsets.UTF_8));
    }
}