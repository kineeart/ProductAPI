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

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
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
                encodedPassword
        );

        User savedUser = userRepository.save(user);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getUsername()
        );
    }

    public LoginResponse login(LoginRequest loginRequest)
    {
        User user = userRepository.findByUsername(loginRequest.getUsername())
        .orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"khong dung"));
        
        if( !passwordEncoder.matches(loginRequest.getPassword(), user.getPassword()))
        {
         throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "khong dung");
        }
        return new LoginResponse("Thay roi");
    }
}