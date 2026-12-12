package com.wajba.configuration.rateLimiter;

import com.wajba.rateLimiter.SlidingWindowRateLimiter;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class RateLimiterConfiguration implements WebMvcConfigurer
{
    private final SlidingWindowRateLimiter slidingWindowRateLimiter;

    public RateLimiterConfiguration(SlidingWindowRateLimiter slidingWindowRateLimiter)
    {
        this.slidingWindowRateLimiter = slidingWindowRateLimiter;
    }

    @Override
    public void addInterceptors(InterceptorRegistry interceptorRegistry)
    {
        interceptorRegistry.addInterceptor(slidingWindowRateLimiter).addPathPatterns("/api/**");
    }
}
