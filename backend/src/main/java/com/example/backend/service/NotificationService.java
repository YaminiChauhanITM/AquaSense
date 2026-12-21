package com.example.backend.service;

import com.example.backend.entity.Notification;
import com.example.backend.entity.User;
import com.example.backend.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class NotificationService {
    private final NotificationRepository notifications;
    public NotificationService(NotificationRepository notifications){this.notifications=notifications;}
    public Notification create(User recipient,String title,String message){
        Notification notification=new Notification(); notification.setRecipient(recipient);
        notification.setTitle(title); notification.setMessage(message); notification.setRead(false);
        return notifications.save(notification);
    }
    public java.util.List<Notification> forUser(Long userId){
        return notifications.findByRecipientIdOrderByCreatedAtDesc(userId);
    }
    public void markRead(Long notificationId,Long userId){
        Notification notification=notifications.findById(notificationId).orElseThrow();
        if(notification.getRecipient()==null||!notification.getRecipient().getId().equals(userId))throw new org.springframework.security.access.AccessDeniedException("Access denied");
        notification.setRead(true); notifications.save(notification);
    }
}
