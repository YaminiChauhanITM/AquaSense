package com.example.backend.controller;

import com.example.backend.dto.AuthDtos;
import com.example.backend.entity.User;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.impl.AuthServiceImpl;
import com.example.backend.security.JwtService;
import com.example.backend.repository.PasswordResetTokenRepository;
import com.example.backend.repository.RefreshTokenRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthControllerTest {
    @Test
    void missingRefreshCookieReturnsUnauthorizedWithoutTreatingAnAnonymousSessionAsAConflict() {
        AuthController controller = new AuthController(null, null, null, false, 7, "Strict");

        assertEquals(HttpStatus.UNAUTHORIZED, controller.refresh(new MockHttpServletRequest(),
                new MockHttpServletResponse()).getStatusCode());
    }

    @Test
    void refreshCookieLifetimeMatchesConfiguredRefreshDays() {
        UserRepository users = mock(UserRepository.class);
        AuthDtos.LoginRequest request = new AuthDtos.LoginRequest();
        request.setUsername("alice");
        request.setPassword("password123");
        User user = new User();
        user.setId(1L);
        user.setUsername("alice");
        user.setPassword(new BCryptPasswordEncoder().encode("password123"));
        user.setRole(com.example.backend.enums.Role.CITIZEN);
        when(users.findByUsername("alice")).thenReturn(Optional.of(user));
        StaticListableBeanFactory factory = new StaticListableBeanFactory();
        AuthServiceImpl authService = new AuthServiceImpl(users, mock(RefreshTokenRepository.class),
                mock(PasswordResetTokenRepository.class), new BCryptPasswordEncoder(),
                new JwtService("test-only-secret-key-that-is-at-least-32-characters-long", 15),
                factory.getBeanProvider(org.springframework.mail.javamail.JavaMailSender.class),
                2, false, "", "", "");
        AuthController controller = new AuthController(authService, authService, users, false, 2, "Strict");
        MockHttpServletResponse response = new MockHttpServletResponse();

        controller.login(request, response);

        List<String> cookies = response.getHeaders("Set-Cookie").stream().toList();
        assertTrue(cookies.stream().anyMatch(cookie -> cookie.contains("refresh_token=")
                && cookie.contains("Max-Age=172800")));
        assertTrue(cookies.stream().anyMatch(cookie -> cookie.contains("XSRF-TOKEN=")
                && cookie.contains("Max-Age=172800") && cookie.contains("Path=/")));

        MockHttpServletResponse csrfResponse = new MockHttpServletResponse();
        Map<String, String> csrf = controller.csrf(new MockHttpServletRequest(), csrfResponse).getBody();
        assertTrue(csrf.get("csrfToken").length() > 0);
        assertTrue(csrfResponse.getHeader("Set-Cookie").contains("XSRF-TOKEN=" + csrf.get("csrfToken")));
        assertTrue(csrfResponse.getHeader("Set-Cookie").contains("Path=/"));
    }

    @Test
    void crossSiteCookiesRequireSecureTransport() {
        assertThrows(IllegalArgumentException.class,
                () -> new AuthController(null, null, null, false, 7, "None"));
    }
}
