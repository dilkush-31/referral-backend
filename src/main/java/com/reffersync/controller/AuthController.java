package com.reffersync.controller;

import com.reffersync.dto.Dto;
import com.reffersync.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * POST /api/auth/register
     * Register a new employee or admin
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody Dto.RegisterRequest request) {
        try {
            Dto.AuthResponse response = authService.register(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Dto.MessageResponse.builder().success(false).message(e.getMessage()).build());
        }
    }

    /**
     * POST /api/auth/login
     * Login and receive JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody Dto.LoginRequest request) {
        try {
            Dto.AuthResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(401).body(
                    Dto.MessageResponse.builder().success(false).message("Invalid email or password").build());
        }
    }
}
