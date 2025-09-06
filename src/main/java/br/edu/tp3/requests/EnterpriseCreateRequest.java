package br.edu.tp3.requests;

import jakarta.validation.constraints.NotEmpty;

public record EnterpriseCreateRequest(
        @NotEmpty
        String name
) {
}
