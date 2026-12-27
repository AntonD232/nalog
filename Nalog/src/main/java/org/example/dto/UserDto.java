package org.example.dto;

import org.example.entity.Role;

public record UserDto(
    Integer id,
    String username,
    String lastName,
    String firstName,
    String middleName,
    Role role
) {
}
