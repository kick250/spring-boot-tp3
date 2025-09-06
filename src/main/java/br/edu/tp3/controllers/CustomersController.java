package br.edu.tp3.controllers;

import br.edu.tp3.entities.CustomerEntity;
import br.edu.tp3.exceptions.EnterpriseNotFoundException;
import br.edu.tp3.exceptions.CustomerNotFoundException;
import br.edu.tp3.requests.CustomerCreateRequest;
import br.edu.tp3.requests.CustomerUpdateRequest;
import br.edu.tp3.responses.CustomerResponse;
import br.edu.tp3.services.CustomersService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
@AllArgsConstructor
public class CustomersController {
    private final CustomersService customersService;

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAll() {
        List<CustomerEntity> customers = customersService.getAll();
        var responseBody = customers.stream().map(CustomerResponse::new).toList();
        return ResponseEntity.ok(responseBody);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getById(@PathVariable("id") Long id) {
        try {
            CustomerEntity customer = customersService.getById(id);
            return ResponseEntity.ok(new CustomerResponse(customer));
        } catch (CustomerNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<String> create(@Valid @RequestBody CustomerCreateRequest request) {
        try {
            customersService.create(request.fullName(), request.email(), request.enterpriseId());
            return ResponseEntity.status(201).body("Cliente criado com sucesso.");
        } catch (EnterpriseNotFoundException e) {
            return ResponseEntity.badRequest().body("A empresa deve existir.");
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable("id") Long id, @Valid @RequestBody CustomerUpdateRequest request) {
        try {
            customersService.update(id, request.fullName(), request.email());
            return ResponseEntity.ok("Cliente atualizado com sucesso.");
        } catch (CustomerNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable("id") Long id) {
        try {
            customersService.delete(id);
            return ResponseEntity.ok("Cliente deletado com sucesso.");
        } catch (CustomerNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
