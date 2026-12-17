package com.practice.product_api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.practice.product_api.AuthService;
import com.practice.product_api.dto.LoginRequest;
import com.practice.product_api.dto.LoginResponse;
import com.practice.product_api.dto.RegisterRequest;
import com.practice.product_api.dto.RegisterResponse;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequestMapping("/api/auth")
public class AuthController
{
    private final AuthService authService;
    public AuthController(AuthService authService)
    {
        this.authService = authService;
    }

    @PostMapping("/register")    
  public ResponseEntity<RegisterResponse> register(
   @Valid @RequestBody RegisterRequest request
  )
  {
    RegisterResponse response = authService.register(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

    @PostMapping("/login")
 
    
      public ResponseEntity<LoginResponse> login( @Valid @RequestBody LoginRequest loginRequest)
      {
        LoginResponse response = authService.login(loginRequest);
        return ResponseEntity.ok(response);
      }

   
}
