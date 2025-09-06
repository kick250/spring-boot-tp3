package br.edu.tp3.requests;

public record EmployeeCreateRequest(
        String fullName,
        String email,
        Long enterpriseId
) {
}
