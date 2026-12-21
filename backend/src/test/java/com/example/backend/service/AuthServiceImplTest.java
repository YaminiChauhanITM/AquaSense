package com.example.backend.service;

import com.example.backend.dto.AuthDtos;
import com.example.backend.entity.PasswordResetToken;
import com.example.backend.entity.RefreshToken;
import com.example.backend.entity.User;
import com.example.backend.repository.PasswordResetTokenRepository;
import com.example.backend.repository.RefreshTokenRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.security.JwtService;
import com.example.backend.security.TokenHash;
import com.example.backend.service.impl.AuthServiceImpl;
import com.example.backend.service.impl.PasswordResetDeliveryException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.mail.internet.MimeMessage;

import java.io.InputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.mail.javamail.MimeMessagePreparator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceImplTest {
    @Test
    void refreshTokenDatabaseExpiryMatchesConfiguredDays() {
        RefreshTokenRepository refreshTokens = mock(RefreshTokenRepository.class);
        User user = new User();
        user.setId(5L);
        AuthServiceImpl service = new AuthServiceImpl(mock(UserRepository.class), refreshTokens,
                mock(PasswordResetTokenRepository.class), mock(PasswordEncoder.class),
                new JwtService("test-only-secret-key-that-is-at-least-32-characters-long", 15),
                mailProvider(null), 2, false, "", "", "");
        Instant before = Instant.now();

        String rawToken = service.createRefreshToken(user);

        org.mockito.ArgumentCaptor<RefreshToken> stored =
                org.mockito.ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokens).save(stored.capture());
        assertEquals(TokenHash.sha256(rawToken), stored.getValue().getTokenHash());
        assertTrue(stored.getValue().getExpiresAt().isAfter(before.plusSeconds(2 * 86400 - 1)));
        assertTrue(stored.getValue().getExpiresAt().isBefore(Instant.now().plusSeconds(2 * 86400 + 1)));
    }

    @Test
    void resetTokenIsHashedMailedExpiresAndCanOnlyBeUsedOnce() {
        UserRepository users = mock(UserRepository.class);
        RefreshTokenRepository refreshTokens = mock(RefreshTokenRepository.class);
        PasswordResetTokenRepository resetTokens = mock(PasswordResetTokenRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtService jwtService = new JwtService("test-only-secret-key-that-is-at-least-32-characters-long", 15);
        CapturingMailSender mailSender = new CapturingMailSender();
        ObjectProvider<JavaMailSender> mailSenders = mailProvider(mailSender);
        User user = new User();
        user.setId(14L);
        user.setUsername("alice");
        user.setEmail("alice@example.test");
        when(users.findByUsername("alice")).thenReturn(Optional.of(user));
        when(resetTokens.findAllByUserIdAndUsedFalse(14L)).thenReturn(new ArrayList<>());
        AuthServiceImpl service = new AuthServiceImpl(users, refreshTokens, resetTokens, passwordEncoder, jwtService,
                mailSenders, 7, true, "no-reply@example.test", "https://portal.example.test", "smtp.example.test");

        AuthDtos.ForgotPasswordRequest forgot = new AuthDtos.ForgotPasswordRequest();
        forgot.setUsername("alice");
        service.forgotPassword(forgot);

        String link = mailSender.message.getText();
        assertTrue(link.contains("https://portal.example.test/#/reset-password?token="));
        Matcher tokenMatcher = Pattern.compile("token=([A-Za-z0-9_-]+)").matcher(link);
        assertTrue(tokenMatcher.find());
        String rawToken = tokenMatcher.group(1);
        org.mockito.ArgumentCaptor<PasswordResetToken> storedToken =
                org.mockito.ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(resetTokens).save(storedToken.capture());
        PasswordResetToken reset = storedToken.getValue();
        assertEquals(TokenHash.sha256(rawToken), reset.getTokenHash());
        assertNotEquals(rawToken, reset.getTokenHash());
        assertTrue(reset.getExpiresAt().isAfter(Instant.now()));
        assertTrue(reset.getExpiresAt().isBefore(Instant.now().plusSeconds(1801)));

        when(resetTokens.findByTokenHashForUpdate(TokenHash.sha256(rawToken))).thenReturn(Optional.of(reset));
        when(passwordEncoder.encode("new-password")).thenReturn("encoded-password");
        AuthDtos.ResetPasswordRequest request = new AuthDtos.ResetPasswordRequest();
        request.setToken(rawToken);
        request.setNewPassword("new-password");
        service.resetPassword(request);
        assertEquals("encoded-password", user.getPassword());
        assertTrue(reset.isUsed());
        verify(refreshTokens).revokeAllByUserId(14L);

        assertThrows(IllegalArgumentException.class, () -> service.resetPassword(request));
    }

    @Test
    void forgotPasswordClearlyFailsWhenEmailDeliveryIsNotConfigured() {
        UserRepository users = mock(UserRepository.class);
        RefreshTokenRepository refreshTokens = mock(RefreshTokenRepository.class);
        PasswordResetTokenRepository resetTokens = mock(PasswordResetTokenRepository.class);
        ObjectProvider<JavaMailSender> mailSenders = mailProvider(null);
        AuthServiceImpl service = new AuthServiceImpl(users, refreshTokens, resetTokens, mock(PasswordEncoder.class),
                new JwtService("test-only-secret-key-that-is-at-least-32-characters-long", 15), mailSenders, 7,
                false, "", "", "");
        AuthDtos.ForgotPasswordRequest request = new AuthDtos.ForgotPasswordRequest();
        request.setUsername("alice");

        PasswordResetDeliveryException exception = assertThrows(PasswordResetDeliveryException.class,
                () -> service.forgotPassword(request));

        assertTrue(exception.getMessage().contains("APP_PASSWORD_RESET_EMAIL_ENABLED"));
        verify(resetTokens, never()).save(any(PasswordResetToken.class));
    }

    @Test
    void expiredResetTokensAreRejected() {
        UserRepository users = mock(UserRepository.class);
        PasswordResetTokenRepository resetTokens = mock(PasswordResetTokenRepository.class);
        PasswordResetToken reset = new PasswordResetToken();
        reset.setTokenHash(TokenHash.sha256("expired-token"));
        reset.setExpiresAt(Instant.now().minusSeconds(1));
        when(resetTokens.findByTokenHashForUpdate(TokenHash.sha256("expired-token"))).thenReturn(Optional.of(reset));
        AuthServiceImpl service = new AuthServiceImpl(users, mock(RefreshTokenRepository.class), resetTokens,
                mock(PasswordEncoder.class), new JwtService("test-only-secret-key-that-is-at-least-32-characters-long", 15),
                mailProvider(null), 7,
                false, "", "", "");
        AuthDtos.ResetPasswordRequest request = new AuthDtos.ResetPasswordRequest();
        request.setToken("expired-token");
        request.setNewPassword("new-password");

        assertThrows(IllegalArgumentException.class, () -> service.resetPassword(request));
    }

    @Test
    void registrationTrimsUsernameBeforeCheckingAndReturningIt() {
        UserRepository users = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        when(users.findByUsername("alice")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(users.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(8L);
            return saved;
        });
        AuthServiceImpl service = new AuthServiceImpl(users, mock(RefreshTokenRepository.class),
                mock(PasswordResetTokenRepository.class), passwordEncoder,
                new JwtService("test-only-secret-key-that-is-at-least-32-characters-long", 15),
                mailProvider(null), 7, false, "", "", "");
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest();
        request.setUsername(" alice ");
        request.setPassword("password123");

        AuthDtos.AuthResponse response = service.register(request);

        assertEquals("alice", response.getUser().getUsername());
        verify(users).findByUsername("alice");
    }

    private ObjectProvider<JavaMailSender> mailProvider(JavaMailSender mailSender) {
        StaticListableBeanFactory factory = new StaticListableBeanFactory();
        if (mailSender != null) factory.addBean("mailSender", mailSender);
        return factory.getBeanProvider(JavaMailSender.class);
    }

    private static class CapturingMailSender implements JavaMailSender {
        private SimpleMailMessage message;

        @Override public MimeMessage createMimeMessage() { throw new UnsupportedOperationException(); }
        @Override public MimeMessage createMimeMessage(InputStream inputStream) { throw new UnsupportedOperationException(); }
        @Override public void send(MimeMessage mimeMessage) { throw new UnsupportedOperationException(); }
        @Override public void send(MimeMessage... mimeMessages) { throw new UnsupportedOperationException(); }
        @Override public void send(MimeMessagePreparator mimeMessagePreparator) { throw new UnsupportedOperationException(); }
        @Override public void send(MimeMessagePreparator... mimeMessagePreparators) { throw new UnsupportedOperationException(); }
        @Override public void send(SimpleMailMessage message) { this.message = message; }
        @Override public void send(SimpleMailMessage... messages) { this.message = messages[0]; }
    }
}
