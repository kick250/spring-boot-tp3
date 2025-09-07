package br.edu.tp3.requests;

public record SupplierCreateRequest(
        String name,
        String email,
        String address,
        Long enterpriseId
) {
}
