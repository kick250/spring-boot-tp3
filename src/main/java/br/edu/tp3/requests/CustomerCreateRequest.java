package br.edu.tp3.requests;

public record CustomerCreateRequest(
        String fullName,
        String email,
        Long enterpriseId
) {
}
