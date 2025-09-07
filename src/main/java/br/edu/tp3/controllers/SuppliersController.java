package br.edu.tp3.controllers;

import br.edu.tp3.entities.SupplierEntity;
import br.edu.tp3.exceptions.EnterpriseNotFoundException;
import br.edu.tp3.exceptions.SupplierNotFoundException;
import br.edu.tp3.requests.SupplierCreateRequest;
import br.edu.tp3.requests.SupplierUpdateRequest;
import br.edu.tp3.responses.SupplierResponse;
import br.edu.tp3.services.SuppliersService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/suppliers")
@AllArgsConstructor
public class SuppliersController {
    private final SuppliersService suppliersService;

    @GetMapping
    public ResponseEntity<List<SupplierResponse>> getAll() {
        List<SupplierEntity> suppliers = suppliersService.getAll();
        List<SupplierResponse> response = suppliers.stream().map(SupplierResponse::new).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupplierResponse> getById(@PathVariable Long id) {
        try {
            SupplierEntity supplier = suppliersService.getById(id);
            SupplierResponse response = new SupplierResponse(supplier);
            return ResponseEntity.ok(response);
        } catch (SupplierNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<String> create(@Valid @RequestBody SupplierCreateRequest request) {
        try {
            suppliersService.create(request.name(), request.email(), request.address(), request.enterpriseId());
            return ResponseEntity.status(201).body("Fornecedor criado com sucesso.");
        } catch (EnterpriseNotFoundException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable Long id, @Valid @RequestBody SupplierUpdateRequest request) {
        try {
            suppliersService.update(id, request.name(), request.email(), request.address());
            return ResponseEntity.ok("Fornecedor atualizado com sucesso.");
        } catch (SupplierNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        try {
            suppliersService.delete(id);
            return ResponseEntity.ok("Fornecedor deletado com sucesso.");
        } catch (SupplierNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
