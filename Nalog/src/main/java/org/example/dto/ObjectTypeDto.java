package org.example.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

public record ObjectTypeDto(

        @JsonProperty(access = JsonProperty.Access.READ_ONLY)
        Integer id,

        @NotBlank
        @Size(max = 100)
        String name,

        @Size(max = 250)
        String description,

        @NotNull
        Integer taxTypeId

) {
}
