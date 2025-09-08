package br.edu.tp3.responses;

import br.edu.tp3.entities.CustomerEntity;

public record CustomerResponse(
    Long id,
    String fullName,
    String email,
    Long enterpriseId,
    String enterpriseName
) {
    public CustomerResponse(CustomerEntity customer) {
        this(customer.getId(), customer.getFullName(), customer.getEmail(), customer.getEnterpriseId(), customer.getEnterpriseName());
    }
}
