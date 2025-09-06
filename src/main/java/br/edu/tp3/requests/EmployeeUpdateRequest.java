package br.edu.tp3.requests;

public record EmployeeUpdateRequest(
        String fullName,
        String email
) {
}
