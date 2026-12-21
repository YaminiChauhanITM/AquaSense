package com.example.backend.controller;

import com.example.backend.dto.NotificationResponse;
import com.example.backend.entity.User;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.NotificationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notifications;
    private final UserRepository users;
    public NotificationController(NotificationService notifications,UserRepository users){this.notifications=notifications;this.users=users;}

    @GetMapping
    public List<NotificationResponse> history(Authentication authentication){
        User user=users.findByUsername(authentication.getName()).orElseThrow();
        return notifications.forUser(user.getId()).stream()
                .map(notification -> new NotificationResponse(
                        notification.getId(),
                        notification.getTitle(),
                        notification.getMessage(),
                        notification.isRead(),
                        notification.getCreatedAt()))
                .toList();
    }

    @PutMapping("/{id}/read")
    public void read(@PathVariable Long id,Authentication authentication){
        User user=users.findByUsername(authentication.getName()).orElseThrow();
        notifications.markRead(id,user.getId());
    }
}
