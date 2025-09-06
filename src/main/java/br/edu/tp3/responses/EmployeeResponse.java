package br.edu.tp3.responses;

import br.edu.tp3.entities.EmployeeEntity;

public record EmployeeResponse(
        Long id,
        String fullName,
        String email
) {
    public EmployeeResponse(EmployeeEntity employee) {
        this(employee.getId(), employee.getFullName(), employee.getEmail());
    }
}
