package br.edu.tp3.services;

import br.edu.tp3.entities.EnterpriseEntity;
import br.edu.tp3.exceptions.EnterpriseNotFoundException;
import br.edu.tp3.repositories.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class EnterprisesService {
    private final EnterprisesRepository enterpriseRepository;
    private final CustomersRepository customersRepository;
    private final EmployeesRepository employeesRepository;
    private final ProductsRepository productsRepository;
    private final SuppliersRepository suppliersService;

    public List<EnterpriseEntity> getAll() {
        return enterpriseRepository.findAll();
    }

    public EnterpriseEntity getById(Long id) throws EnterpriseNotFoundException {
        return enterpriseRepository.findById(id).orElseThrow(EnterpriseNotFoundException::new);
    }

    public void create(String name) {
        EnterpriseEntity enterprise = new EnterpriseEntity(name);
        enterpriseRepository.save(enterprise);
    }

    public void update(Long id, String newName) throws EnterpriseNotFoundException {
        EnterpriseEntity enterprise = enterpriseRepository.findById(id).orElseThrow(EnterpriseNotFoundException::new);
        enterprise.setName(newName);
        enterpriseRepository.save(enterprise);
    }

    public void delete(Long id) throws EnterpriseNotFoundException {
        EnterpriseEntity enterprise = enterpriseRepository.findById(id).orElseThrow(EnterpriseNotFoundException::new);
        customersRepository.deleteAll(enterprise.getCustomers());
        employeesRepository.deleteAll(enterprise.getEmployees());
        productsRepository.deleteAll(enterprise.getProducts());
        suppliersService.deleteAll(enterprise.getSuppliers());
        enterpriseRepository.delete(enterprise);
    }
}
