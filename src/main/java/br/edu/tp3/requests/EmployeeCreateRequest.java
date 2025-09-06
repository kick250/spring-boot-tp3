package br.edu.tp3.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record EmployeeCreateRequest(
        @NotEmpty
        String fullName,
        @NotEmpty
        @Email
        String email,
        @NotNull
        Long enterpriseId
) {
}
