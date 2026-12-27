package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.UserDto;
import org.example.dto.UserRequest;
import org.example.entity.Role;
import org.example.entity.User;
import org.example.repo.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final SessionRegistry sessions;

    public List<UserDto> users() { return users.findAll().stream().map(this::toDto).toList(); }

    @Transactional
    public UserDto save(Integer id, UserRequest request, String actor) {
        User user = id == null ? new User() : require(id);
        String oldUsername = user.getUsername();
        boolean self = actor.equals(oldUsername);
        if (self && request.role() != Role.ADMIN) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя снять собственную роль администратора");
        boolean passwordChanged = request.password() != null && !request.password().isBlank();
        if (id == null && !passwordChanged) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Пароль обязателен для нового пользователя");
        if (passwordChanged) {
            if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Пароль должен содержать не более 72 байт");
            user.setPassword(passwordEncoder.encode(request.password()));
        }
        boolean credentialsChanged = id != null && (passwordChanged || !oldUsername.equals(request.username()) || user.getRole() != request.role());
        user.setUsername(request.username());
        user.setLastName(request.lastName());
        user.setFirstName(request.firstName());
        user.setMiddleName(request.middleName());
        user.setRole(request.role());
        UserDto result = toDto(users.saveAndFlush(user));
        if (credentialsChanged) expireSessions(oldUsername);
        return result;
    }

    @Transactional
    public void delete(Integer id, String actor) {
        User user = require(id);
        if (actor.equals(user.getUsername())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя удалить собственную учётную запись");
        users.delete(user);
        users.flush();
        expireSessions(user.getUsername());
    }

    private User require(Integer id) {
        return users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
    }

    private void expireSessions(String username) {
        for (Object principal : sessions.getAllPrincipals()) {
            if (principal instanceof UserDetails details && username.equals(details.getUsername())) {
                sessions.getAllSessions(principal, false).forEach(session -> session.expireNow());
            }
        }
    }

    private UserDto toDto(User e) {
        return new UserDto(e.getId(), e.getUsername(), e.getLastName(), e.getFirstName(), e.getMiddleName(), e.getRole());
    }
}
