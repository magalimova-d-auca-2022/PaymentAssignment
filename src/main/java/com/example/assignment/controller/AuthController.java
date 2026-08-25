package com.example.assignment.controller;

import com.example.assignment.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            String token = authService.login(
                    request.username(),
                    request.password()
            );

            return ResponseEntity.ok(new TokenResponse(token));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401)
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        String token = extractToken(authorization);

        if (token == null) {
            return ResponseEntity.status(401)
                    .body(new ErrorResponse("Authorization token is required"));
        }

        try {
            authService.logout(token);
            return ResponseEntity.ok().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401)
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    private String extractToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }

        return authorization.substring(7);
    }

    public record LoginRequest(String username, String password) {
    }

    public record TokenResponse(String token) {
    }

    public record ErrorResponse(String error) {
    }
}