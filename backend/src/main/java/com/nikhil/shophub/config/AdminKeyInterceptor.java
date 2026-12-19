package com.nikhil.shophub.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Guards /api/admin/** with a shared key sent in the X-Admin-Key header.
 * If no key is configured, every admin request is refused, so a fresh deploy is never open.
 */
public class AdminKeyInterceptor implements HandlerInterceptor {

    static final String HEADER = "X-Admin-Key";

    private final byte[] expectedKey;

    public AdminKeyInterceptor(String configuredKey) {
        this.expectedKey = configuredKey == null || configuredKey.isBlank()
                ? null
                : configuredKey.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true; // let CORS preflight through; the real request is still checked
        }
        String sent = request.getHeader(HEADER);
        if (expectedKey != null && sent != null
                && MessageDigest.isEqual(expectedKey, sent.getBytes(StandardCharsets.UTF_8))) {
            return true;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return false;
    }
}
