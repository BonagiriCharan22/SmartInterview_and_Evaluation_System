package com.smartinterview.controller;

import com.smartinterview.dto.*;
import com.smartinterview.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final com.smartinterview.service.GeminiService geminiService;

    public AuthController(AuthService authService, com.smartinterview.service.GeminiService geminiService) {
        this.authService = authService;
        this.geminiService = geminiService;
    }

    @GetMapping("/debug-ai")
    public ResponseEntity<String> debugAi() {
        return ResponseEntity.ok(geminiService.testConnection());
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, String>> me(java.security.Principal principal) {
        return ResponseEntity.ok(Map.of("username", principal.getName()));
    }
}
