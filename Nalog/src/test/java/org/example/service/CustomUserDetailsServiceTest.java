package org.example.service;

import org.example.entity.Role;
import org.example.entity.User;
import org.example.repo.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {
    @Mock private UserRepository users;
    @InjectMocks private CustomUserDetailsService service;

    @Test
    @DisplayName("1. Авторизация загружает пользователя и его роль")
    void loadsExistingUserWithRole() {
        User user = new User();
        user.setUsername("inspector1");
        user.setPassword("encoded-password");
        user.setRole(Role.INSPECTOR);
        when(users.findByUsername("inspector1")).thenReturn(Optional.of(user));

        var details = service.loadUserByUsername("inspector1");

        assertEquals("inspector1", details.getUsername());
        assertEquals("encoded-password", details.getPassword());
        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_INSPECTOR")));
    }

    @Test
    @DisplayName("2. Неизвестный пользователь не может авторизоваться")
    void rejectsUnknownUser() {
        when(users.findByUsername("unknown")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("unknown"));
    }
}
