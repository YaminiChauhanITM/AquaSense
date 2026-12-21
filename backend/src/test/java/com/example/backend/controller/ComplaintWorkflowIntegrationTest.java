package com.example.backend.controller;

import com.example.backend.entity.User;
import com.example.backend.enums.Role;
import com.example.backend.repository.UserRepository;
import com.example.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static com.jayway.jsonpath.JsonPath.read;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ComplaintWorkflowIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository users;
    @Autowired private JwtService jwtService;

    @Test
    void citizenAdminAndOfficerCompleteComplaintWorkflow() throws Exception {
        String citizenToken = token("workflow-citizen", Role.CITIZEN);
        String adminToken = token("workflow-admin", Role.ADMIN);
        String officerToken = token("workflow-officer", Role.WATER_OFFICER);

        MvcResult submitted = mockMvc.perform(post("/api/complaints/add")
                        .header("Authorization", "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Resident","address":"1 Main Street","zone":"North",
                                 "complaintType":"Water Leakage","phoneNumber":"555-0100",
                                 "emailAddress":"resident@example.test","description":"Leaking pipe"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andReturn();
        long complaintId = ((Number) read(submitted.getResponse().getContentAsString(), "$.id")).longValue();

        mockMvc.perform(put("/api/admin/complaints/{id}/assign", complaintId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"officerId\":" + userId("workflow-officer") + ",\"remarks\":\"Assigned\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"));

        mockMvc.perform(put("/api/officer/complaints/{id}/accept", complaintId)
                        .header("Authorization", "Bearer " + officerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(put("/api/officer/complaints/{id}/investigation", complaintId)
                        .header("Authorization", "Bearer " + officerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"investigationNotes\":\"Site inspected\",\"status\":\"INVESTIGATION\",\"remarks\":\"Investigating\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INVESTIGATION"));

        mockMvc.perform(put("/api/officer/complaints/{id}/resolve", complaintId)
                        .header("Authorization", "Bearer " + officerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resolutionDetails\":\"Pipe repaired\",\"resolutionEvidence\":\"\",\"remarks\":\"Resolved\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        mockMvc.perform(get("/api/complaints/my")
                        .header("Authorization", "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("RESOLVED"));

        MvcResult history = mockMvc.perform(get("/api/complaints/my/{id}/history", complaintId)
                        .header("Authorization", "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andReturn();
        assertTrue(history.getResponse().getContentAsString().contains("RESOLVED"));

        mockMvc.perform(get("/api/notifications")
                        .header("Authorization", "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").exists());
    }

    private String token(String username, Role role) {
        User user = new User(username, "test-only-password");
        user.setRole(role);
        user.setEnabled(true);
        return jwtService.generateAccessToken(users.save(user));
    }

    private Long userId(String username) {
        return users.findByUsername(username).orElseThrow().getId();
    }
}
