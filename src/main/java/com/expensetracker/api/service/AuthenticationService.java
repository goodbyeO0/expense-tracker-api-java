package com.expensetracker.api.service;

import com.expensetracker.api.dto.LoginUserDto;
import com.expensetracker.api.dto.RegisterUserDto;
import com.expensetracker.api.entity.User;
import com.expensetracker.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public User signup(RegisterUserDto input) {
        log.info("Attempting to register user with username: {}", input.getUsername());

        if (userRepository.existsByUsername(input.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + input.getUsername());
        }

        if (userRepository.existsByEmail(input.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + input.getEmail());
        }

        User user = User.builder()
                .fullName(input.getFullName())
                .username(input.getUsername())
                .email(input.getEmail())
                .password(passwordEncoder.encode(input.getPassword()))
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully with username: {}", input.getUsername());
        return savedUser;
    }

    public User authenticate(LoginUserDto input) {
        log.info("Attempting to authenticate user: {}", input.getUsername());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        input.getUsername(),
                        input.getPassword()));

        User user = userRepository.findByUsername(input.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + input.getUsername()));

        log.info("User authenticated successfully: {}", input.getUsername());
        return user;
    }
}
