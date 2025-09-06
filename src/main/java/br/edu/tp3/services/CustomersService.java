package br.edu.tp3.services;

import br.edu.tp3.entities.CustomerEntity;
import br.edu.tp3.exceptions.CustomerNotFoundException;
import br.edu.tp3.exceptions.EnterpriseNotFoundException;
import br.edu.tp3.repositories.CustomersRepository;
import br.edu.tp3.repositories.EnterprisesRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CustomersService {
    private final CustomersRepository customersRepository;
    private final EnterprisesRepository enterpriseRepository;

    public List<CustomerEntity> getAll() {
        return customersRepository.findAll();
    }

    public CustomerEntity getById(Long id) throws CustomerNotFoundException {
        return customersRepository.findById(id).orElseThrow(CustomerNotFoundException::new);
    }

    public void create(String fullName, String email, Long enterpriseId) throws EnterpriseNotFoundException {
        var enterprise = enterpriseRepository.findById(enterpriseId).orElseThrow(EnterpriseNotFoundException::new);
        CustomerEntity customer = new CustomerEntity(fullName, email, enterprise);
        customersRepository.save(customer);
    }

    public void update(Long id, String fullName, String email) throws CustomerNotFoundException {
        CustomerEntity customer = customersRepository.findById(id).orElseThrow(CustomerNotFoundException::new);
        customer.setFullName(fullName);
        customer.setEmail(email);
        customersRepository.save(customer);
    }

    public void delete(Long id) throws CustomerNotFoundException {
        CustomerEntity customer = customersRepository.findById(id).orElseThrow(CustomerNotFoundException::new);
        customersRepository.delete(customer);
    }
}
