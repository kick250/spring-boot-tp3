package br.edu.tp3.controllers;

import br.edu.tp3.entities.EnterpriseEntity;
import br.edu.tp3.exceptions.EnterpriseNotFoundException;
import br.edu.tp3.requests.EnterpriseCreateRequest;
import br.edu.tp3.requests.EnterpriseUpdateRequest;
import br.edu.tp3.responses.EnterpriseResponse;
import br.edu.tp3.services.EnterprisesService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/enterprises")
@AllArgsConstructor
public class EnterprisesController {
    private final EnterprisesService enterpriseService;

    @GetMapping
    public ResponseEntity<List<EnterpriseResponse>> getAll() {
        List<EnterpriseEntity> enterprises = enterpriseService.getAll();
        List<EnterpriseResponse> response = enterprises.stream().map(EnterpriseResponse::new).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnterpriseResponse> getById(@PathVariable("id") Long id) {
        try {
            EnterpriseEntity enterprise = enterpriseService.getById(id);
            EnterpriseResponse response = new EnterpriseResponse(enterprise);
            return ResponseEntity.ok(response);
        } catch (EnterpriseNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<String> create(@Valid @RequestBody EnterpriseCreateRequest enterpriseRequest) {
        enterpriseService.create(enterpriseRequest.name());
        return ResponseEntity.status(201).body("Empresa criada com sucesso");
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable("id") Long id, @Valid @RequestBody EnterpriseUpdateRequest enterpriseRequest) {
        try {
            enterpriseService.update(id, enterpriseRequest.name());
            return ResponseEntity.ok("Empresa atualizada com sucesso");
        } catch (EnterpriseNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable("id") Long id) {
        try {
            enterpriseService.delete(id);
            return ResponseEntity.ok("Empresa deletada com sucesso");
        } catch (EnterpriseNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
