package com.example.backend.service;

import com.example.backend.dto.DemoAdminSetupRequest;
import com.example.backend.entity.User;
import com.example.backend.enums.Role;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.impl.DemoAdminSetupService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DemoAdminSetupServiceTest {
    private static final String SETUP_TOKEN = "test-only-demo-admin-setup-token-32";

    @Test
    void rejectsAnInvalidSetupTokenBeforeCheckingOrCreatingUsers() {
        UserRepository users = mock(UserRepository.class);
        DemoAdminSetupService service = new DemoAdminSetupService(users, mock(PasswordEncoder.class), SETUP_TOKEN);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.createAdmin(request("incorrect-token-that-is-long-enough")));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(users, never()).save(any(User.class));
    }

    @Test
    void createsOnlyAnEnabledAdminAndStoresTheEncodedPassword() {
        UserRepository users = mock(UserRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(users.existsByRole(Role.ADMIN)).thenReturn(false);
        when(users.findByUsername("admin")).thenReturn(Optional.empty());
        when(encoder.encode("a-strong-password")).thenReturn("bcrypt-encoded-value");
        when(users.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        DemoAdminSetupService service = new DemoAdminSetupService(users, encoder, SETUP_TOKEN);

        service.createAdmin(new DemoAdminSetupRequest(
                SETUP_TOKEN, " admin ", "admin@example.test", "a-strong-password"));

        org.mockito.ArgumentCaptor<User> saved = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(users).save(saved.capture());
        assertEquals("admin", saved.getValue().getUsername());
        assertEquals("admin@example.test", saved.getValue().getEmail());
        assertEquals("bcrypt-encoded-value", saved.getValue().getPassword());
        assertEquals(Role.ADMIN, saved.getValue().getRole());
        assertTrue(saved.getValue().isEnabled());
    }

    @Test
    void rejectsAnyUsernameOtherThanAdmin() {
        UserRepository users = mock(UserRepository.class);
        DemoAdminSetupService service = new DemoAdminSetupService(users, mock(PasswordEncoder.class), SETUP_TOKEN);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.createAdmin(new DemoAdminSetupRequest(
                        SETUP_TOKEN, "another-admin", "admin@example.test", "a-strong-password")));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(users, never()).save(any(User.class));
    }

    @Test
    void refusesToCreateAnotherAdminAfterSetupIsComplete() {
        UserRepository users = mock(UserRepository.class);
        when(users.existsByRole(Role.ADMIN)).thenReturn(true);
        DemoAdminSetupService service = new DemoAdminSetupService(users, mock(PasswordEncoder.class), SETUP_TOKEN);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.createAdmin(request(SETUP_TOKEN)));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(users, never()).save(any(User.class));
    }

    private DemoAdminSetupRequest request(String token) {
        return new DemoAdminSetupRequest(token, "admin", "admin@example.test", "a-strong-password");
    }
}
