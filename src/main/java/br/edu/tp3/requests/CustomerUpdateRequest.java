package br.edu.tp3.requests;

public record CustomerUpdateRequest(
        String fullName,
        String email
) {
}
