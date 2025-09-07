package br.edu.tp3.requests;

public record SupplierUpdateRequest(
    String name,
    String email,
    String address
) {
}
