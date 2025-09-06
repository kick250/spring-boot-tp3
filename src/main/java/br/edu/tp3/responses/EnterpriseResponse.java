package br.edu.tp3.responses;

import br.edu.tp3.entities.EnterpriseEntity;

public record EnterpriseResponse(
        Long id,
        String name
) {
    public EnterpriseResponse(EnterpriseEntity enterprise) {
        this(enterprise.getId(), enterprise.getName());
    }
}
