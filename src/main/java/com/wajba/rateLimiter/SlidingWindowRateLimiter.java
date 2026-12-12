package com.wajba.rateLimiter;

import com.wajba.shared.exception.RateLimiterExceededException;
import com.wajba.shared.utility.Utility;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Duration;

@Slf4j
@Component
public class SlidingWindowRateLimiter implements HandlerInterceptor
{
    private final StringRedisTemplate stringRedisTemplate;
    private final ClientIpResolver clientIpResolver;

    public SlidingWindowRateLimiter(StringRedisTemplate stringRedisTemplate, ClientIpResolver clientIpResolver)
    {
        this.stringRedisTemplate = stringRedisTemplate;
        this.clientIpResolver = clientIpResolver;
    }

    @Override
    public boolean preHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object handler)
    {
        if(!(handler instanceof HandlerMethod handlerMethod))
        {
            return true;
        }

        RateLimiter rateLimiter = findRateLimiter(handlerMethod);
        if(rateLimiter == null)
        {
            throw new IllegalArgumentException("@RateLimit on " + endpointName(handlerMethod) + " needs max requests greater than or equal one and window seconds greater than or equal one.");
        }

        String notebookKey = "rate-limit:" + endpointName(handlerMethod) + ":" + clientId(httpServletRequest, rateLimiter.perUser());

        try
        {
            checkLimit(notebookKey, rateLimiter, httpServletResponse);
        }
        catch(DataAccessException ex)
        {
            log.warn("Rate limiter skipped because redis failed: {}", ex.getMessage());
        }
        return true;
    }

    private void checkLimit(String notebookKey, RateLimiter rateLimiter, HttpServletResponse httpServletResponse)
    {
        Long now = System.currentTimeMillis();

        Long windowMillis = rateLimiter.windowSeconds() * 1000L;

        Long windowStart = now - windowMillis;

        ZSetOperations<String, String> notebook = stringRedisTemplate.opsForZSet();

        notebook.removeRangeByScore(notebookKey, 0, windowStart);

        String thisRequest = now + "-" + Utility.generateSixDigitsCode();

        notebook.add(notebookKey, thisRequest, now);

        stringRedisTemplate.expire(notebookKey, Duration.ofMillis(windowMillis));

        Long count = notebook.zCard(notebookKey);

        if(count == null)
        {
            return;
        }

        if(count > rateLimiter.maxRequests())
        {
            notebook.remove(notebookKey, thisRequest);

            throw new RateLimiterExceededException("Too many requests, please try again later.");
        }

        httpServletResponse.setHeader("X-RateLimiter-Limit", String.valueOf(rateLimiter.maxRequests()));
        httpServletResponse.setHeader("X-RateLimiter-Remaining", String.valueOf(rateLimiter.maxRequests() - count));
    }

    private RateLimiter findRateLimiter(HandlerMethod handlerMethod)
    {
        RateLimiter onMethod = handlerMethod.getMethodAnnotation(RateLimiter.class);
        if(onMethod != null)
        {
            return onMethod;
        }

        return AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getBeanType(), RateLimiter.class);
    }

    private String endpointName(HandlerMethod handlerMethod)
    {
        Class<?> controllerClass = ClassUtils.getUserClass(handlerMethod.getBeanType());
        return controllerClass.getSimpleName() + "." + handlerMethod.getMethod().getName();
    }

    private String clientId(HttpServletRequest httpServletRequest, Boolean perUser)
    {
        if(perUser)
        {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            Boolean loggedIn = authentication != null && authentication.isAuthenticated() && !(authentication instanceof AnonymousAuthenticationToken);
            if(loggedIn)
            {
                return "user:" + authentication.getName();
            }

        }
        return "ip:" + clientIpResolver.resolve(httpServletRequest);
    }
}
