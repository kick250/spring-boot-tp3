package br.edu.tp3.services;

import br.edu.tp3.entities.SupplierEntity;
import br.edu.tp3.exceptions.EnterpriseNotFoundException;
import br.edu.tp3.exceptions.SupplierNotFoundException;
import br.edu.tp3.repositories.EnterprisesRepository;
import br.edu.tp3.repositories.SuppliersRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class SuppliersService {
    private final SuppliersRepository suppliersRepository;
    private final EnterprisesRepository enterprisesRepository;

    public List<SupplierEntity> getAll() {
        return suppliersRepository.findAll();
    }

    public SupplierEntity getById(Long id) throws SupplierNotFoundException {
        return suppliersRepository.findById(id).orElseThrow(SupplierNotFoundException::new);
    }

    public void create(String name, String email, String address, Long enterpriseId) throws EnterpriseNotFoundException {
        var enterprise = enterprisesRepository.findById(enterpriseId).orElseThrow(EnterpriseNotFoundException::new);
        var supplier = new SupplierEntity(name, email, address, enterprise);
        suppliersRepository.save(supplier);
    }

    public void update(Long id, String newName, String newEmail, String newAddress) throws SupplierNotFoundException {
        var supplier = suppliersRepository.findById(id).orElseThrow(SupplierNotFoundException::new);
        supplier.setName(newName);
        supplier.setEmail(newEmail);
        supplier.setAddress(newAddress);
        suppliersRepository.save(supplier);
    }

    public void delete(Long id) throws SupplierNotFoundException {
        var supplier = suppliersRepository.findById(id).orElseThrow(SupplierNotFoundException::new);
        suppliersRepository.delete(supplier);
    }
}
