package br.edu.tp3.responses;

import br.edu.tp3.entities.SupplierEntity;

public record SupplierResponse(
        Long id,
        String name,
        String email,
        String address,
        Long enterpriseId,
        String enterpriseName
) {
    public SupplierResponse(SupplierEntity supplier) {
        this(supplier.getId(), supplier.getName(), supplier.getEmail(), supplier.getAddress(), supplier.getEnterpriseId(), supplier.getEnterpriseName());
    }
}
