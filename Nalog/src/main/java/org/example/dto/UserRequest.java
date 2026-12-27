package org.example.dto;

import org.example.entity.Role;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;

public record UserRequest(
    @NotBlank @Size(max = 50) String username,
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) @Size(min = 8, max = 72) String password,
    @NotBlank @Size(max = 50) String lastName,
    @NotBlank @Size(max = 50) String firstName,
    @Size(max = 50) String middleName,
    @NotNull Role role
) {
}
