package com.example.backend.controller;

import com.example.backend.enums.Role;
import com.example.backend.repository.UserRepository;
import com.example.backend.entity.User;
import com.example.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;

import static com.jayway.jsonpath.JsonPath.read;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@TestPropertySource(properties = {
        "app.jwt.secret=integration-test-only-secret-with-at-least-32-chars",
        "app.demo-admin.setup-token=integration-test-only-demo-bootstrap-token-32"
})
class DemoAdminSetupIntegrationTest {
    private static final String SETUP_TOKEN = "integration-test-only-demo-bootstrap-token-32";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void createsAdminOnlyOnceInTheIsolatedDemoDatabaseAndAllowsLogin() throws Exception {
        mockMvc.perform(get("/api/admin/analytics"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/demo-admin/setup"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.available").value(true));

        mockMvc.perform(post("/api/demo-admin/setup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(setupRequest("wrong-token-long-enough-for-validation")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/demo-admin/setup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(setupRequest(SETUP_TOKEN)))
                .andExpect(status().isCreated());

        User created = users.findByUsername("admin").orElseThrow();
        assertEquals(Role.ADMIN, created.getRole());
        assertTrue(created.getPassword().startsWith("$2"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"incorrect-local-password\"}"))
                .andExpect(status().isUnauthorized());

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"local-demo-password-strong\"}"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.user.role").value("ADMIN"))
                .andReturn();

        String adminToken = read(login.getResponse().getContentAsString(), "$.accessToken");
        mockMvc.perform(get("/api/admin/analytics")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        assertRoleCannotAccessAdminAnalytics("demo-citizen", Role.CITIZEN);
        assertRoleCannotAccessAdminAnalytics("demo-officer", Role.WATER_OFFICER);

        mockMvc.perform(post("/api/demo-admin/setup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(setupRequest(SETUP_TOKEN)))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/api/demo-admin/setup"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.available").value(false));
    }

    private void assertRoleCannotAccessAdminAnalytics(String username, Role role) throws Exception {
        User user = new User(username, passwordEncoder.encode("test-only-password"));
        user.setRole(role);
        user.setEnabled(true);
        String token = jwtService.generateAccessToken(users.save(user));

        mockMvc.perform(get("/api/admin/analytics")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    private String setupRequest(String token) {
        return "{\"setupToken\":\"" + token
                + "\",\"username\":\"admin\",\"email\":\"admin@example.test\","
                + "\"password\":\"local-demo-password-strong\"}";
    }
}
