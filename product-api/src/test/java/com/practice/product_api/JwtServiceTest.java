
package com.practice.product_api;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.practice.product_api.service.JwtService;

import javax.crypto.SecretKey;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    private static final String SECRET =
            "MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=";

    private static final long EXPIRATION = 86400000;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, EXPIRATION);
    }

    @Test
    void generateToken_ShouldCreateValidToken() {

        String token = jwtService.generateToken("kien");

        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token));
    }

    @Test
    void extractUsername_ShouldReturnCorrectUsername() {

        String token = jwtService.generateToken("kien");

        String username = jwtService.extractUsername(token);

        assertEquals("kien", username);
    }

    @Test
    void isTokenValid_ShouldReturnFalse_WhenTokenIsExpired() {

        SecretKey secretKey = Keys.hmacShaKeyFor(
                io.jsonwebtoken.io.Decoders.BASE64.decode(SECRET)
        );

        String expiredToken = Jwts.builder()
                .subject("kien")
                .issuedAt(new Date(System.currentTimeMillis() - 2000))
                .expiration(new Date(System.currentTimeMillis() - 1000))
                .signWith(secretKey)
                .compact();

        assertFalse(jwtService.isTokenValid(expiredToken));
    }

    @Test
    void isTokenValid_ShouldReturnFalse_WhenTokenIsModified() {

        String token = jwtService.generateToken("kien");

        String modifiedToken = token.substring(0, token.length() - 2) + "ab";

        assertFalse(jwtService.isTokenValid(modifiedToken));
    }
}
