package br.edu.tp3.controllers;

import br.edu.tp3.entities.ProductEntity;
import br.edu.tp3.exceptions.EnterpriseNotFoundException;
import br.edu.tp3.exceptions.ProductNotFoundException;
import br.edu.tp3.requests.ProductCreateRequest;
import br.edu.tp3.requests.ProductUpdateRequest;
import br.edu.tp3.responses.ProductResponse;
import br.edu.tp3.services.ProductsService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@AllArgsConstructor
public class ProductsController {
    private final ProductsService productsService;

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAll() {
        List<ProductEntity> products = productsService.getAll();
        var responseBody = products.stream().map(ProductResponse::new).toList();
        return ResponseEntity.ok(responseBody);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable("id") Long id) {
        try {
            ProductEntity product = productsService.getById(id);
            var responseBody = new ProductResponse(product);
            return ResponseEntity.ok(responseBody);
        } catch (ProductNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<String> create(@Valid @RequestBody ProductCreateRequest request) {
        try {
            productsService.create(request.name(), request.price(), request.enterpriseId());
            return ResponseEntity.status(201).body("Produto criado com sucesso.");
        } catch (EnterpriseNotFoundException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable("id") Long id, @Valid @RequestBody ProductUpdateRequest request) {
        try {
            productsService.update(id, request.name(), request.price());
            return ResponseEntity.ok("Produto atualizado com sucesso.");
        } catch (ProductNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable("id") Long id) {
        try {
            productsService.delete(id);
            return ResponseEntity.ok("Produto deletado com sucesso.");
        } catch (ProductNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
