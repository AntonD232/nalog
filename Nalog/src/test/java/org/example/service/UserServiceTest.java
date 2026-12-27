package org.example.service;

import org.example.dto.UserRequest;
import org.example.entity.Role;
import org.example.entity.User;
import org.example.repo.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock private UserRepository users;

    @Test
    @DisplayName("10. При создании пользователя пароль хешируется BCrypt и назначается роль")
    void createsUserWithEncodedPassword() {
        var encoder = new BCryptPasswordEncoder(4);
        var service = new UserService(users, encoder, new SessionRegistryImpl());
        var request = new UserRequest("newInspector", "TestPassword123!", "Иванова", "Анна", null, Role.INSPECTOR);
        when(users.saveAndFlush(any(User.class))).thenAnswer(call -> {
            User user = call.getArgument(0);
            user.setId(6);
            return user;
        });

        var result = service.save(null, request, "admin");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(users).saveAndFlush(captor.capture());
        assertNotEquals(request.password(), captor.getValue().getPassword());
        assertTrue(encoder.matches(request.password(), captor.getValue().getPassword()));
        assertEquals(6, result.id());
        assertEquals(Role.INSPECTOR, result.role());
    }
}
