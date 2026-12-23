package com.practice.product_api;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.practice.product_api.dto.LoginRequest;
import com.practice.product_api.dto.LoginResponse;
import com.practice.product_api.dto.RegisterRequest;
import com.practice.product_api.dto.RegisterResponse;
import com.practice.product_api.service.JwtService;
import com.practice.product_api.service.RefreshTokenService;

@Service
public class AuthService {

   private final UserRepository userRepository;
private final PasswordEncoder passwordEncoder;
private final JwtService jwtService;
private final RefreshTokenService refreshTokenService;

public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService,
        RefreshTokenService refreshTokenService
) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
    this.refreshTokenService = refreshTokenService;
}

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        String encodedPassword = passwordEncoder.encode(
                request.getPassword()
        );

        User user = new User(
                request.getUsername(),
                encodedPassword,Role.USER
        );

        User savedUser = userRepository.save(user);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getUsername()
        );
    }
public LoginResponse login(LoginRequest request) {

    User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password"
            ));

    if (!passwordEncoder.matches(
            request.getPassword(),
            user.getPassword()
    )) {
        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid username or password"
        );
    }

    String accessToken = jwtService.generateToken(user.getUsername());

    String refreshToken = refreshTokenService.createRefreshToken(user);

    return new LoginResponse(
            accessToken,
            refreshToken,
            jwtService.getExpiration() / 1000
    );
}
}