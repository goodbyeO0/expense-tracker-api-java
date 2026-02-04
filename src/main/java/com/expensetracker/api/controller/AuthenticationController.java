package com.expensetracker.api.controller;

import com.expensetracker.api.dto.LoginResponse;
import com.expensetracker.api.dto.LoginUserDto;
import com.expensetracker.api.dto.RegisterUserDto;
import com.expensetracker.api.entity.User;
import com.expensetracker.api.service.AuthenticationService;
import com.expensetracker.api.service.JwtService;
import com.expensetracker.api.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequestMapping("/api/auth")
@RestController
@RequiredArgsConstructor
public class AuthenticationController {

    private final JwtService jwtService;
    private final AuthenticationService authenticationService;
    private final UserService userService;

    @PostMapping("/signup")
    public ResponseEntity<User> register(@Valid @RequestBody RegisterUserDto registerUserDto) {
        log.info("Registration request for username: {}", registerUserDto.getUsername());
        User registeredUser = authenticationService.signup(registerUserDto);
        userService.initializeUserData(registeredUser);
        return ResponseEntity.ok(registeredUser);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticate(@Valid @RequestBody LoginUserDto loginUserDto) {
        log.info("Login request for username: {}", loginUserDto.getUsername());
        User authenticatedUser = authenticationService.authenticate(loginUserDto);

        String jwtToken = jwtService.generateToken(authenticatedUser);

        LoginResponse loginResponse = LoginResponse.builder()
                .token(jwtToken)
                .expiresIn(jwtService.getExpirationTime())
                .username(authenticatedUser.getUsername())
                .fullName(authenticatedUser.getFullName())
                .build();

        log.info("User {} logged in successfully", loginUserDto.getUsername());
        return ResponseEntity.ok(loginResponse);
    }
}
