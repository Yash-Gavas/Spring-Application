package com.booking.controller;

import com.booking.dto.AuthenticationRequest;
import com.booking.dto.AuthenticationResponse;
import com.booking.dto.RegisterRequest;
import com.booking.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {
    
    private final AuthenticationService authenticationService;
    
    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authenticationService.register(request));
    }
    
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> authenticate(@Valid @RequestBody AuthenticationRequest request) {
        return ResponseEntity.ok(authenticationService.authenticate(request));
    }
    
    @GetMapping("/verify-email")
    public ResponseEntity<Map<String, String>> verifyEmail(@RequestParam String token) {
        String message = authenticationService.verifyEmail(token);
        return ResponseEntity.ok(Map.of("message", message));
    }
    
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@RequestBody Map<String, String> request) {
        String message = authenticationService.forgotPassword(request.get("email"));
        return ResponseEntity.ok(Map.of("message", message));
    }
    
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @RequestParam String token,
            @RequestBody Map<String, String> request
    ) {
        String message = authenticationService.resetPassword(token, request.get("newPassword"));
        return ResponseEntity.ok(Map.of("message", message));
    }
}
