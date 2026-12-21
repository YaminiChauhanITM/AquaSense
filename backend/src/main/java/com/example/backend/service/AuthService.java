package com.example.backend.service;

import com.example.backend.dto.AuthDtos;
import com.example.backend.dto.UserResponse;

public interface AuthService {
    AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request);
    AuthDtos.AuthResponse login(AuthDtos.LoginRequest request);
    AuthDtos.AuthResponse refresh(String refreshToken);
    void logout(String refreshToken);
    void forgotPassword(AuthDtos.ForgotPasswordRequest request);
    void resetPassword(AuthDtos.ResetPasswordRequest request);
    UserResponse me(String username);
}
