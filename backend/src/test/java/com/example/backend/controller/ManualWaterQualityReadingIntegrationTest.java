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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ManualWaterQualityReadingIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository users;
    @Autowired private JwtService jwtService;

    @Test
    void officerCanSaveReadingAndPublicDashboardCanRetrieveIt() throws Exception {
        User officer = new User("reading-officer", "test-only-password");
        officer.setRole(Role.WATER_OFFICER);
        officer.setEnabled(true);
        String token = jwtService.generateAccessToken(users.save(officer));

        mockMvc.perform(get("/api/water-quality/readings"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/water-quality/readings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"location":"North station","ph":7.2,"totalDissolvedSolids":420,
                                 "turbidity":1.1,"temperature":22.5}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.location").value("North station"));

        mockMvc.perform(get("/api/water-quality/readings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].location").value("North station"))
                .andExpect(jsonPath("$[0].ph").value(7.2))
                .andExpect(jsonPath("$[0].totalDissolvedSolids").value(420));
    }

    @Test
    void citizenCannotSubmitManualReadings() throws Exception {
        User citizen = new User("reading-citizen", "test-only-password");
        citizen.setRole(Role.CITIZEN);
        citizen.setEnabled(true);
        String token = jwtService.generateAccessToken(users.save(citizen));

        mockMvc.perform(post("/api/water-quality/readings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"location":"North station","ph":7.2,"totalDissolvedSolids":420,
                                 "turbidity":1.1,"temperature":22.5}
                                """))
                .andExpect(status().isForbidden());
    }
}
