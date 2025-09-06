package br.edu.tp3.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;

public record CustomerUpdateRequest(
        @NotEmpty
        String fullName,
        @NotEmpty
        @Email
        String email
) {
}
