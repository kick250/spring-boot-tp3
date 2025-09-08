package br.edu.tp3.controllers;

import br.edu.tp3.exceptions.EmployeeNotFoundException;
import br.edu.tp3.exceptions.EnterpriseNotFoundException;
import br.edu.tp3.requests.EmployeeCreateRequest;
import br.edu.tp3.requests.EmployeeUpdateRequest;
import br.edu.tp3.responses.EmployeeResponse;
import br.edu.tp3.services.EmployeesService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
@AllArgsConstructor
public class EmployeesController {
    private final EmployeesService employeesService;

    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> getAll() {
        var employees = employeesService.getAll();
        var responseBody = employees.stream().map(EmployeeResponse::new).toList();
        return ResponseEntity.ok(responseBody);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getById(@PathVariable("id") Long id) {
        try {
            var employee = employeesService.getById(id);
            var responseBody = new EmployeeResponse(employee);
            return ResponseEntity.ok(responseBody);
        } catch (EmployeeNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<String> create(@Valid @RequestBody EmployeeCreateRequest request) {
        try {
            employeesService.create(request.fullName(), request.email(), request.enterpriseId());
            return ResponseEntity.status(201).body("Funcionário criado com sucesso.");
        } catch (EnterpriseNotFoundException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable("id") Long id, @Valid @RequestBody EmployeeUpdateRequest request) {
        try {
            employeesService.update(id, request.fullName(), request.email());
            return ResponseEntity.ok("Funcionário atualizado com sucesso.");
        } catch (EmployeeNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable("id") Long id) {
        try {
            employeesService.delete(id);
            return ResponseEntity.ok("Funcionário deletado com sucesso.");
        } catch (EmployeeNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}