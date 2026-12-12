package com.wajba.filter;

import com.wajba.api.jwt.contract.IJwt;
import com.wajba.api.jwt.dto.ClaimsDto;
import com.wajba.api.jwt.enums.TokenType;
import com.wajba.api.jwt.jwtService.AuthenticationCookieService;
import com.wajba.api.token.contract.ITokenBlacklistService;
import com.wajba.api.users.service.WajbaUsersDetailService;
import com.wajba.shared.exception.ResourceNotFoundException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter
{

    private final IJwt iJwt;

    private final ApplicationContext applicationContext;

    private final ITokenBlacklistService iTokenBlacklistService;

    public JwtFilter(IJwt iJwt, ApplicationContext applicationContext, ITokenBlacklistService iTokenBlacklistService)
    {
        this.iJwt = iJwt;
        this.applicationContext = applicationContext;
        this.iTokenBlacklistService = iTokenBlacklistService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException
    {

        String token = resolveToken(request);

        if(token != null)
        {
            try
            {
                ClaimsDto claimsDto = iJwt.extractAllClaims(token);
                if(!claimsDto.tokenType().equals(TokenType.ACCESS_TOKEN.name()) || iTokenBlacklistService.isBlacklisted(claimsDto.jti()) || iTokenBlacklistService.isRevoked(claimsDto.userId(),claimsDto.issuedAt()))
                {
                    throw new BadCredentialsException("Invalid token");
                }
                UserDetails userDetails = applicationContext.getBean(WajbaUsersDetailService.class)
                        .loadUserByUserId(claimsDto.userId());
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                usernamePasswordAuthenticationToken.setDetails(new WebAuthenticationDetails(request));
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
            }
            catch (JwtException | IllegalArgumentException | BadCredentialsException | ResourceNotFoundException e)
            {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }

    private String resolveToken(HttpServletRequest httpServletRequest)
    {
        String token = httpServletRequest.getHeader("Authorization");
        if(token != null && token.startsWith("Bearer "))
        {
            return token.substring(7);
        }
        if(httpServletRequest.getCookies() != null)
        {
            for(Cookie cookie : httpServletRequest.getCookies())
            {
                if(AuthenticationCookieService.ACCESS_COOKIE.equals(cookie.getName()))
                {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}
