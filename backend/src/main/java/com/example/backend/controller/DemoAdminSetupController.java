package com.example.backend.controller;

import com.example.backend.dto.DemoAdminSetupRequest;
import com.example.backend.service.impl.DemoAdminSetupService;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("demo")
@RequestMapping("/api/demo-admin/setup")
public class DemoAdminSetupController {
    private final DemoAdminSetupService setupService;

    public DemoAdminSetupController(DemoAdminSetupService setupService) {
        this.setupService = setupService;
    }

    @GetMapping
    public SetupStatus status() {
        return new SetupStatus(setupService.isAvailable());
    }

    @PostMapping
    public ResponseEntity<Void> createAdmin(@Valid @RequestBody DemoAdminSetupRequest request) {
        setupService.createAdmin(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    public record SetupStatus(boolean available) {
    }
}
