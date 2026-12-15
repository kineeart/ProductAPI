package com.practice.product_api;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordConfigTest {

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    @Test
    void shouldEncodePassword() {
        String rawPassword = "password123";

        String encodedPassword = encoder.encode(rawPassword);

        assertNotEquals(rawPassword, encodedPassword);
        assertTrue(encoder.matches(rawPassword, encodedPassword));
    }

    @Test
    void shouldRejectIncorrectPassword() {
        String encodedPassword = encoder.encode("password123");

        assertFalse(encoder.matches("wrongpassword", encodedPassword));
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {
        String firstHash = encoder.encode("password123");
        String secondHash = encoder.encode("password123");

        assertNotEquals(firstHash, secondHash);
        assertTrue(encoder.matches("password123", firstHash));
        assertTrue(encoder.matches("password123", secondHash));
    }
}