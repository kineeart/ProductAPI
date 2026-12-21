package com.practice.product_api.service;

import java.util.Collections;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.practice.product_api.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority; // quyền lấy từ database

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

        return new User(user.getUsername(), user.getPassword(), Collections.singletonList(new SimpleGrantedAuthority(user.getRole().name())));
    }
 
   
}
