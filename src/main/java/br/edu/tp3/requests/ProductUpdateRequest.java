package br.edu.tp3.requests;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ProductUpdateRequest(
        @NotEmpty
        String name,
        @NotNull
        @Positive
        Double price
) {
}
