package com.example.backend.controller;

import com.example.backend.dto.NotificationResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotificationControllerTest {
    @Test
    void notificationResponseDoesNotExposeRecipientCredentials() throws Exception {
        var response = new NotificationResponse(
                7L,
                "Complaint updated",
                "Your complaint is now in progress.",
                false,
                null);
        String json = new ObjectMapper().writeValueAsString(response);

        assertTrue(json.contains("\"title\":\"Complaint updated\""));
        assertFalse(json.contains("recipient"));
        assertFalse(json.contains("password"));
        assertFalse(json.contains("bcrypt-hash"));
    }
}
