package com.studyrats.infrastructure.security.cookie;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class RefreshTokenCookieFactory {

    private static final String COOKIE_NAME = "refreshToken";

    @Value("${security.refresh-token.expiration-days:7}")
    private long expirationDays;

    public ResponseCookie createCookie(String token, HttpServletRequest request) {
        boolean isSecure = request.isSecure() || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
        
        return ResponseCookie.from(COOKIE_NAME, token)
                .httpOnly(true)
                .secure(isSecure)
                .path("/api/auth")
                .maxAge(expirationDays * 24 * 60 * 60)
                .sameSite("Lax")
                .build();
    }

    public ResponseCookie createClearCookie(HttpServletRequest request) {
        boolean isSecure = request.isSecure() || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));

        return ResponseCookie.from(COOKIE_NAME, "")
                .httpOnly(true)
                .secure(isSecure)
                .path("/api/auth")
                .maxAge(0)
                .sameSite("Lax")
                .build();
    }

    public void addCookieToHeaders(HttpHeaders headers, ResponseCookie cookie) {
        headers.add(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
