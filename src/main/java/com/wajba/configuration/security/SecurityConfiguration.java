package com.wajba.configuration.security;

import com.wajba.api.google.configuration.GoogleOauth2SuccessHandler;
import com.wajba.filter.JwtFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration
{
    private final UserDetailsService userDetailsService;
    private final JwtFilter jwtFilter;
    private final GoogleOauth2SuccessHandler googleOauth2SuccessHandler;
    private final String frontendUrl;

    public SecurityConfiguration(UserDetailsService userDetailsService, JwtFilter jwtFilter,
                                 GoogleOauth2SuccessHandler googleOauth2SuccessHandler,
                                 @Value("${wajba.frontend.url}") String frontendUrl)
    {
        this.userDetailsService = userDetailsService;
        this.jwtFilter = jwtFilter;
        this.googleOauth2SuccessHandler = googleOauth2SuccessHandler;
        this.frontendUrl = frontendUrl;
    }
    @Bean
    public AuthenticationProvider authenticationProvider(BCryptPasswordEncoder bCryptPasswordEncoder)
    {
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider(userDetailsService);
        daoAuthenticationProvider.setPasswordEncoder(bCryptPasswordEncoder);
        return daoAuthenticationProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception
    {
        httpSecurity.csrf(AbstractHttpConfigurer::disable);
        httpSecurity.authorizeHttpRequests
                (
                        authorize -> authorize.requestMatchers
                                (
                                        "/api/v1/auth/register",
                                        "/actuator/health/**", "/actuator/info",
                                        "/swagger-ui.html","/swagger-ui/**",
                                        "/v3/api-docs","/v3/api-docs/**",
                                        "/api/v1/otp/**",
                                        "/api/v1/auth/login",
                                        "/error",
                                        "/api/v1/auth/refresh",
                                        "/api/v1/completeUserRegistration",
                                        "/api/v1/password/reset",
                                        "/api/v1/auth/checkExistingUser"
                                )
                                .permitAll()
                                .anyRequest()
                                .authenticated()
                )
                .sessionManagement
                        (
                                session -> session.sessionCreationPolicy
                                        (
                                                SessionCreationPolicy.STATELESS
                                        )
                        )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .oauth2Login(oauth -> oauth
                        .successHandler(googleOauth2SuccessHandler)
                        .failureHandler((request, response, exception) ->
                                response.sendRedirect(frontendUrl + "/login?error=google-failed")));

        return httpSecurity.build();
    }

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder()
    {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationProvider authenticationProvider)
    {
        return new ProviderManager(authenticationProvider);
    }
}
