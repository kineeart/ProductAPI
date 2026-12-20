package com.practice.product_api.service;

import java.util.Collection;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.practice.product_api.UserRepository;

import io.jsonwebtoken.lang.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    final UserRepository userRepository;
    public CustomUserDetailsService(UserRepository userRepository)
    {
        this.userRepository = userRepository;
    }
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        com.practice.product_api.User user = userRepository.findByUsername(username).orElseThrow(()-> new UsernameNotFoundException("username not found"));

        return new User(user.getUsername(), user.getPassword(), Collections.emptyList());
    }
 
   
}
