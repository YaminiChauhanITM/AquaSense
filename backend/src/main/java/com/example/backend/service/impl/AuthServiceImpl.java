package com.example.backend.service.impl;

import com.example.backend.dto.AuthDtos;
import com.example.backend.dto.UserResponse;
import com.example.backend.entity.PasswordResetToken;
import com.example.backend.entity.RefreshToken;
import com.example.backend.entity.User;
import com.example.backend.enums.Role;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.repository.PasswordResetTokenRepository;
import com.example.backend.repository.RefreshTokenRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.security.JwtService;
import com.example.backend.security.TokenHash;
import com.example.backend.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {
    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordResetTokenRepository resetTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final long refreshDays;
    private final ObjectProvider<JavaMailSender> mailSenders;
    private final boolean resetEmailEnabled;
    private final String resetEmailFrom;
    private final String resetFrontendUrl;
    private final String smtpHost;
    private final SecureRandom random = new SecureRandom();

    public AuthServiceImpl(UserRepository users, RefreshTokenRepository refreshTokens,
                           PasswordResetTokenRepository resetTokens, PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           ObjectProvider<JavaMailSender> mailSenders,
                           @Value("${app.jwt.refresh-days:7}") long refreshDays,
                           @Value("${app.password-reset.email-enabled:false}") boolean resetEmailEnabled,
                           @Value("${app.password-reset.from:}") String resetEmailFrom,
                           @Value("${app.password-reset.frontend-url:}") String resetFrontendUrl,
                           @Value("${spring.mail.host:}") String smtpHost) {
        if (refreshDays <= 0) throw new IllegalArgumentException("Refresh token lifetime must be positive");
        this.users=users; this.refreshTokens=refreshTokens; this.resetTokens=resetTokens;
        this.passwordEncoder=passwordEncoder; this.jwtService=jwtService; this.refreshDays=refreshDays;
        this.mailSenders=mailSenders; this.resetEmailEnabled=resetEmailEnabled; this.resetEmailFrom=resetEmailFrom;
        this.resetFrontendUrl=resetFrontendUrl; this.smtpHost=smtpHost;
    }

    @Override
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        if(request.getUsername()==null || request.getUsername().isBlank()) throw new IllegalArgumentException("Username is required");
        if(request.getPassword()==null || request.getPassword().length()<8) throw new IllegalArgumentException("Password must be at least 8 characters");
        String username=request.getUsername().trim();
        if(users.findByUsername(username).isPresent()) throw new IllegalArgumentException("Username already exists");
        User user=new User(); user.setUsername(username); user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName()); user.setEmail(request.getEmail()); user.setRole(Role.CITIZEN); user.setEnabled(true);
        user=users.save(user);
        return new AuthDtos.AuthResponse(jwtService.generateAccessToken(user), toResponse(user));
    }

    @Override
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        User user=users.findByUsername(request.getUsername()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));
        if(!user.isEnabled() || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
        return new AuthDtos.AuthResponse(jwtService.generateAccessToken(user), toResponse(user));
    }

    public String createRefreshToken(User user) {
        String token=generateSecureToken();
        RefreshToken stored=new RefreshToken(); stored.setUser(user); stored.setTokenHash(TokenHash.sha256(token));
        stored.setExpiresAt(Instant.now().plus(Duration.ofDays(refreshDays))); stored.setRevoked(false);
        refreshTokens.save(stored);
        return token;
    }

    @Override
    public AuthDtos.AuthResponse refresh(String refreshToken) {
        if(refreshToken==null || refreshToken.isBlank()) throw new IllegalArgumentException("Refresh token required");
        RefreshToken stored=refreshTokens.findByTokenHash(TokenHash.sha256(refreshToken))
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));
        if(stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) throw new IllegalArgumentException("Invalid refresh token");
        User user=stored.getUser();
        stored.setRevoked(true);
        refreshTokens.save(stored);
        return new AuthDtos.AuthResponse(jwtService.generateAccessToken(user), toResponse(user));
    }

    @Override
    public void logout(String refreshToken) {
        if(refreshToken==null) return;
        refreshTokens.findByTokenHash(TokenHash.sha256(refreshToken)).ifPresent(token -> {token.setRevoked(true); refreshTokens.save(token);});
    }

    @Override
    public void forgotPassword(AuthDtos.ForgotPasswordRequest request) {
        if (request == null || request.getUsername() == null || request.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        JavaMailSender mailSender = requireResetEmailConfigured();
        users.findByUsername(request.getUsername()).ifPresent(user -> {
            if (user.getEmail() == null || user.getEmail().isBlank()) return;
            String token=generateSecureToken();
            resetTokens.findAllByUserIdAndUsedFalse(user.getId()).forEach(existing -> existing.setUsed(true));
            resetTokens.flush();
            PasswordResetToken reset=new PasswordResetToken(); reset.setUser(user); reset.setTokenHash(TokenHash.sha256(token));
            reset.setExpiresAt(Instant.now().plusSeconds(1800)); reset.setUsed(false); resetTokens.save(reset);
            sendResetEmail(mailSender, user.getEmail(), token);
        });
    }

    @Override
    public void resetPassword(AuthDtos.ResetPasswordRequest request) {
        if(request.getNewPassword()==null || request.getNewPassword().length()<8) throw new IllegalArgumentException("Password must be at least 8 characters");
        if(request.getToken()==null || request.getToken().isBlank()) throw new IllegalArgumentException("Invalid reset token");
        PasswordResetToken reset=resetTokens.findByTokenHashForUpdate(TokenHash.sha256(request.getToken()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid reset token"));
        if(reset.isUsed() || !reset.getExpiresAt().isAfter(Instant.now())) throw new IllegalArgumentException("Invalid reset token");
        User user=reset.getUser(); user.setPassword(passwordEncoder.encode(request.getNewPassword())); users.save(user);
        reset.setUsed(true); resetTokens.save(reset);
        refreshTokens.revokeAllByUserId(user.getId());
    }

    @Override
    @Transactional(readOnly=true)
    public UserResponse me(String username) {
        return toResponse(users.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found")));
    }

    private String generateSecureToken(){byte[] bytes=new byte[32]; random.nextBytes(bytes); return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);}

    private JavaMailSender requireResetEmailConfigured() {
        JavaMailSender mailSender = mailSenders.getIfAvailable();
        if (!resetEmailEnabled || smtpHost.isBlank() || resetEmailFrom.isBlank() || resetFrontendUrl.isBlank()
                || mailSender == null) {
            throw new PasswordResetDeliveryException("Password reset email is not configured. Enable APP_PASSWORD_RESET_EMAIL_ENABLED and configure Spring Mail, APP_PASSWORD_RESET_FROM, and APP_PASSWORD_RESET_FRONTEND_URL.");
        }
        return mailSender;
    }

    private void sendResetEmail(JavaMailSender mailSender, String email, String token) {
        String baseUrl=resetFrontendUrl.replaceAll("/+$", "");
        SimpleMailMessage message=new SimpleMailMessage();
        message.setFrom(resetEmailFrom);
        message.setTo(email);
        message.setSubject("AquaSense password reset");
        message.setText("Use this link within 30 minutes to reset your AquaSense password:\n\n"
                + baseUrl + "/#/reset-password?token=" + token
                + "\n\nIf you did not request a password reset, you can ignore this email.");
        try {
            mailSender.send(message);
        } catch (MailException exception) {
            throw new PasswordResetDeliveryException("Password reset email could not be sent. Verify Spring Mail configuration and try again.", exception);
        }
    }

    private UserResponse toResponse(User user){UserResponse r=new UserResponse(); r.setId(user.getId()); r.setUsername(user.getUsername()); r.setFullName(user.getFullName()); r.setEmail(user.getEmail()); r.setRole(user.getRole()); r.setEnabled(user.isEnabled()); return r;}
}
