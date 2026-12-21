package com.practice.product_api;

import com.practice.product_api.dto.LoginRequest;
import com.practice.product_api.dto.LoginResponse;
import com.practice.product_api.dto.RegisterRequest;
import com.practice.product_api.dto.RegisterResponse;
import com.practice.product_api.service.JwtService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;
    
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldRegisterUserSuccessfully() {
        // Arrange
        RegisterRequest request = new RegisterRequest(
                "usertest",
                "password123"
        );

        when(userRepository.existsByUsername("usertest"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    return user;
                });

        // Act
        RegisterResponse response = authService.register(request);

        // Assert
        assertEquals("usertest", response.getUsername());

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals("usertest", savedUser.getUsername());
        assertEquals("encodedPassword", savedUser.getPassword());

        verify(passwordEncoder).encode("password123");
    }

    @Test
    void shouldRejectDuplicateUsername() {
        // Arrange
        RegisterRequest request = new RegisterRequest(
                "usertest",
                "password123"
        );

        when(userRepository.existsByUsername("usertest"))
                .thenReturn(true);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(request)
        );

        // Assert
        assertEquals(409, exception.getStatusCode().value());

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }


@Test
void shoudLoginSuccessfully()
{
  LoginRequest request = new LoginRequest("Usertest", "password123");
  when(userRepository.existsByUsername("Usertest")).thenReturn(false);
  when(passwordEncoder.matches("password123", "encodedpassword")).thenReturn(true);
  when(jwtService.generateToken("Usertest")).thenReturn("mock.jwt.token");
  LoginResponse response = authService.login(request);
     assertNotNull(response);
        assertEquals("mock.jwt.token", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        verify(jwtService).generateToken("kien");
}


@Test
void shouldRejectLoginWithWrongPassword() {
    User user = new User("usertest", "encodedPassword",Role.USER);

    when(userRepository.findByUsername("usertest"))
            .thenReturn(Optional.of(user));

    when(passwordEncoder.matches("wrongPassword", "encodedPassword"))
            .thenReturn(false);

    LoginRequest request = new LoginRequest("usertest", "wrongPassword");

    ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> authService.login(request)
    );
    verify(jwtService, never()).generateToken(anyString());
    assertEquals(401, exception.getStatusCode().value());
}
}