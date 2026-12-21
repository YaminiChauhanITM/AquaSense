package com.example.backend.service.impl;

import com.example.backend.dto.DemoAdminSetupRequest;
import com.example.backend.entity.User;
import com.example.backend.enums.Role;
import com.example.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
@Profile("demo")
public class DemoAdminSetupService {
    private static final String DEMO_ADMIN_USERNAME = "admin";

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String setupToken;

    public DemoAdminSetupService(UserRepository users, PasswordEncoder passwordEncoder,
                                 @Value("${app.demo-admin.setup-token}") String setupToken) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.setupToken = setupToken;
    }

    @Transactional(readOnly = true)
    public boolean isAvailable() {
        return !users.existsByRole(Role.ADMIN);
    }

    @Transactional
    public synchronized void createAdmin(DemoAdminSetupRequest request) {
        if (!matchesSetupToken(request.setupToken())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid demo Admin setup token");
        }
        if (users.existsByRole(Role.ADMIN)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Demo Admin setup is already complete");
        }

        String username = request.username().trim();
        if (!DEMO_ADMIN_USERNAME.equals(username)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Demo Admin username must be admin");
        }
        if (users.findByUsername(username).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username is unavailable");
        }
        String email = request.email().trim();
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be at most 72 UTF-8 bytes");
        }

        User admin = new User();
        admin.setUsername(username);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(request.password()));
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        users.save(admin);
    }

    private boolean matchesSetupToken(String presentedToken) {
        return MessageDigest.isEqual(sha256(setupToken), sha256(presentedToken));
    }

    private byte[] sha256(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
