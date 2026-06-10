package com.studyrats.interfaces.rest.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.studyrats.application.service.AuthService;
import com.studyrats.domain.model.user.User;
import com.studyrats.infrastructure.security.cookie.RefreshTokenCookieFactory;
import com.studyrats.interfaces.rest.dto.auth.AuthResponse;
import com.studyrats.interfaces.rest.dto.auth.AuthenticatedUserResponse;
import com.studyrats.interfaces.rest.dto.auth.LoginRequest;
import com.studyrats.interfaces.rest.dto.auth.RegisterRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenCookieFactory cookieFactory;

    @Value("${security.access-token.expiration-minutes:15}")
    private long accessTokenExpirationMinutes;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest) {

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(request.getPassword())
                .country(request.getCountry())
                .city(request.getCity())
                .course(request.getCourse())
                .institution(request.getInstitution())
                .build();

        AuthService.AuthResult result = authService.register(user);

        return buildAuthResponse(result, httpRequest);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        AuthService.AuthResult result = authService.login(request.getEmail(), request.getPassword());

        return buildAuthResponse(result, httpRequest);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletRequest httpRequest) {

        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        AuthService.AuthResult result = authService.refresh(refreshToken);

        return buildAuthResponse(result, httpRequest);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader,
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletRequest httpRequest) {

        String accessToken = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            accessToken = authHeader.substring(7);
        }

        authService.logout(accessToken, refreshToken);

        ResponseCookie clearCookie = cookieFactory.createClearCookie(httpRequest);

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, clearCookie.toString())
                .build();
    }

    @GetMapping("/me")
    public ResponseEntity<AuthenticatedUserResponse> getMe(Principal principal) {
        if (principal == null || principal.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = authService.getMe(principal.getName());
        return ResponseEntity.ok(mapToAuthenticatedUserResponse(user));
    }

    private ResponseEntity<AuthResponse> buildAuthResponse(AuthService.AuthResult result, HttpServletRequest request) {
        ResponseCookie cookie = cookieFactory.createCookie(result.rawRefreshToken(), request);

        AuthResponse response = AuthResponse.builder()
                .accessToken(result.accessTokenData().getToken())
                .tokenType("Bearer")
                .expiresIn(accessTokenExpirationMinutes * 60)
                .user(mapToAuthenticatedUserResponse(result.user()))
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response);
    }

    private AuthenticatedUserResponse mapToAuthenticatedUserResponse(User user) {
        return AuthenticatedUserResponse.builder()
                .publicId(user.getPublicId())
                .name(user.getName())
                .email(user.getEmail())
                .country(user.getCountry())
                .city(user.getCity())
                .course(user.getCourse())
                .institution(user.getInstitution())
                .build();
    }
}
