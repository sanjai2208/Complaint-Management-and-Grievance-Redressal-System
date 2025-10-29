package com.project.cms.controller;

import com.project.cms.security.JwtProperties;
import com.project.cms.security.JwtTokenService;
import com.project.cms.user.User;
import com.project.cms.user.UserRepo;
import com.project.cms.user.UserService;
import com.project.cms.user.dto.AuthResponse;
import com.project.cms.user.dto.LoginRequest;
import com.project.cms.user.dto.RegisterRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Auth")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final UserRepo userRepository;
    private final JwtTokenService jwtTokenService;
    private final AuthenticationManager authManager;
    private final JwtProperties jwtProps;

    public AuthController(UserService userService,
                          UserRepo userRepository,
                          JwtTokenService jwtTokenService,
                          AuthenticationManager authManager,
                          JwtProperties jwtProps) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.jwtTokenService = jwtTokenService;
        this.authManager = authManager;
        this.jwtProps = jwtProps;
    }

    @Operation(summary = "Register a new user (role USER)")
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        User u = userService.register(req.getEmail(), req.getFullName(), req.getPassword());
        String token = jwtTokenService.generateToken(u.getEmail(), u.getRoles());
        AuthResponse resp = new AuthResponse();
        resp.setAccessToken(token);
        resp.setExpiresInSeconds(jwtProps.getExpirationSeconds());
        resp.setUser(userService.toDto(u));
        return ResponseEntity.ok(resp);
    }

    @Operation(summary = "Login with email and password")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail().toLowerCase(), req.getPassword())
        );
        var email = auth.getName();
        var user = userRepository.findByEmail(email).orElseThrow();
        String token = jwtTokenService.generateToken(user.getEmail(), user.getRoles());
        AuthResponse resp = new AuthResponse();
        resp.setAccessToken(token);
        resp.setExpiresInSeconds(jwtProps.getExpirationSeconds());
        resp.setUser(userService.toDto(user));
        return ResponseEntity.ok(resp);
    }
}
