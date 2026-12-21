
package com.practice.product_api.config;

import com.practice.product_api.Role;
import com.practice.product_api.User;
import com.practice.product_api.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminSeeder {

    @Bean
    CommandLineRunner seedAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username}") String username,
            @Value("${app.admin.password}") String password
    ) {
        return args -> {

            if (userRepository.existsByUsername(username)) {
                return;
            }

            User admin = new User(
                    username,
                    passwordEncoder.encode(password),
                    Role.ADMIN
            );

            userRepository.save(admin);
        };
    }
}
