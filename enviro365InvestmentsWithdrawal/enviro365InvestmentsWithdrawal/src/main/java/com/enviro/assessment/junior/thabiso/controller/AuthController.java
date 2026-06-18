package com.enviro.assessment.junior.thabiso.controller;

import com.enviro.assessment.junior.thabiso.dto.AuthResponse;
import com.enviro.assessment.junior.thabiso.dto.LoginRequest;
import com.enviro.assessment.junior.thabiso.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}