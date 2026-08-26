package com.habitproof.auth;

import com.habitproof.auth.dto.AuthResponse;
import com.habitproof.auth.dto.LoginRequest;
import com.habitproof.auth.dto.SignupRequest;
import com.habitproof.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ApiResponse<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {
        AuthResponse response = authService.signup(request);
        return ApiResponse.success("User registered successfully", response);
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ApiResponse.success("Login successful", response);
    }

    @PostMapping("/google")
    public ApiResponse<AuthResponse> googleAuth(@RequestBody com.habitproof.auth.dto.GoogleAuthRequest request) {
        AuthResponse response = authService.googleAuth(request);
        return ApiResponse.success("Google authentication successful", response);
    }
}
