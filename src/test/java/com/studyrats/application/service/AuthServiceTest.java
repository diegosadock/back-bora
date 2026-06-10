package com.studyrats.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.studyrats.domain.exception.BusinessException;
import com.studyrats.domain.exception.DuplicatedResourceException;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.UserRepository;
import com.studyrats.infrastructure.security.token.AccessTokenData;
import com.studyrats.infrastructure.security.token.AccessTokenService;
import com.studyrats.infrastructure.security.token.InMemoryAccessTokenStore;
import com.studyrats.infrastructure.security.token.RefreshTokenService;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AccessTokenService accessTokenService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private InMemoryAccessTokenStore accessTokenStore;

    @InjectMocks
    private AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@test.com")
                .password("rawPassword")
                .build();
    }

    @Test
    void register_ShouldSaveUserAndReturnTokens_WhenEmailIsUnique() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        
        AccessTokenData mockToken = AccessTokenData.builder().token("access-token").build();
        when(accessTokenService.generateToken(any(User.class))).thenReturn(mockToken);
        when(refreshTokenService.generateToken(any(User.class))).thenReturn("refresh-token");

        // Act
        AuthService.AuthResult result = authService.register(testUser);

        // Assert
        assertNotNull(result);
        assertEquals("access-token", result.accessTokenData().getToken());
        assertEquals("refresh-token", result.rawRefreshToken());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_ShouldThrowException_WhenEmailAlreadyExists() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicatedResourceException.class, () -> authService.register(testUser));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_ShouldReturnTokens_WhenCredentialsAreValid() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        AccessTokenData mockToken = AccessTokenData.builder().token("access-token").build();
        when(accessTokenService.generateToken(any(User.class))).thenReturn(mockToken);
        when(refreshTokenService.generateToken(any(User.class))).thenReturn("refresh-token");

        // Act
        AuthService.AuthResult result = authService.login("test@test.com", "rawPassword");

        // Assert
        assertNotNull(result);
        assertEquals("access-token", result.accessTokenData().getToken());
        assertEquals("refresh-token", result.rawRefreshToken());
    }

    @Test
    void login_ShouldThrowException_WhenEmailNotFound() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(BusinessException.class, () -> authService.login("test@test.com", "rawPassword"));
    }

    @Test
    void login_ShouldThrowException_WhenPasswordIsInvalid() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        // Act & Assert
        assertThrows(BusinessException.class, () -> authService.login("test@test.com", "wrongPassword"));
    }
}
