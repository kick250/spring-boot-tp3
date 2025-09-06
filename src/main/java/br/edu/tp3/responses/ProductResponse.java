package br.edu.tp3.responses;

import br.edu.tp3.entities.ProductEntity;

public record ProductResponse(
        Long id,
        String name,
        double price
) {
    public ProductResponse(ProductEntity product) {
        this(product.getId(), product.getName(), product.getPrice());
    }
}
