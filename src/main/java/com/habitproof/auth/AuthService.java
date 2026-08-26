package com.habitproof.auth;

import com.habitproof.auth.dto.AuthResponse;
import com.habitproof.auth.dto.LoginRequest;
import com.habitproof.auth.dto.SignupRequest;
import com.habitproof.common.AppException;
import com.habitproof.common.ErrorCode;
import com.habitproof.user.UserEntity;
import com.habitproof.user.UserRepository;
import com.habitproof.user.UserStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException(HttpStatus.CONFLICT, ErrorCode.USER_EMAIL_EXISTS, "Email is already registered");
        }

        UserEntity user = UserEntity.builder()
                .publicId(UUID.randomUUID().toString())
                .name(request.getName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .status(UserStatus.ACTIVE)
                .faceEnrolled(false)
                .build();

        userRepository.save(user);

        String token = jwtService.generateToken(user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .publicId(user.getPublicId())
                .email(user.getEmail())
                .name(user.getName())
                .faceEnrolled(user.isFaceEnrolled())
                .build();
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, ErrorCode.AUTH_INVALID_CREDENTIALS, "Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new AppException(HttpStatus.UNAUTHORIZED, ErrorCode.AUTH_INVALID_CREDENTIALS, "Invalid email or password");
        }

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AppException(HttpStatus.FORBIDDEN, ErrorCode.ACCESS_DENIED, "User account is suspended");
        }

        String token = jwtService.generateToken(user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .publicId(user.getPublicId())
                .email(user.getEmail())
                .name(user.getName())
                .faceEnrolled(user.isFaceEnrolled())
                .build();
    }

    @Transactional
    public AuthResponse googleAuth(com.habitproof.auth.dto.GoogleAuthRequest request) {
        String email = (request.getEmail() != null && !request.getEmail().trim().isEmpty())
                ? request.getEmail().trim().toLowerCase()
                : "athlete.google@habitproof.com";

        String name = (request.getName() != null && !request.getName().trim().isEmpty())
                ? request.getName().trim()
                : "Google Athlete";

        UserEntity user = userRepository.findByEmail(email).orElseGet(() -> {
            UserEntity newUser = UserEntity.builder()
                    .publicId(UUID.randomUUID().toString())
                    .name(name)
                    .email(email)
                    .passwordHash(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .status(UserStatus.ACTIVE)
                    .faceEnrolled(false)
                    .build();
            return userRepository.save(newUser);
        });

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AppException(HttpStatus.FORBIDDEN, ErrorCode.ACCESS_DENIED, "User account is suspended");
        }

        String token = jwtService.generateToken(user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .publicId(user.getPublicId())
                .email(user.getEmail())
                .name(user.getName())
                .faceEnrolled(user.isFaceEnrolled())
                .build();
    }
}
