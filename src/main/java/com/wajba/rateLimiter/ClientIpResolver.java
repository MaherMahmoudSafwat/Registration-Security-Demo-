package com.wajba.rateLimiter;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ClientIpResolver
{
    private final Boolean trustProxyHeaders;

    public ClientIpResolver(@Value("${wajba.security.trust-proxy-headers}") Boolean trustProxyHeaders)
    {
        this.trustProxyHeaders = trustProxyHeaders;
    }

    public String resolve(HttpServletRequest httpServletRequest)
    {
        if(trustProxyHeaders)
        {
            String header = httpServletRequest.getHeader("X-Forwarded-For");

            if(header != null)
            {
                String lastIp = header.substring(header.lastIndexOf(',') + 1).trim();
                if(!lastIp.isEmpty() && lastIp.length() <= 45)
                {
                    return lastIp;
                }
            }
        }

        return httpServletRequest.getRemoteAddr();
    }
}
