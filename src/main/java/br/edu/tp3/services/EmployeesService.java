package br.edu.tp3.services;

import br.edu.tp3.entities.EmployeeEntity;
import br.edu.tp3.entities.EnterpriseEntity;
import br.edu.tp3.exceptions.EmployeeNotFoundException;
import br.edu.tp3.exceptions.EnterpriseNotFoundException;
import br.edu.tp3.repositories.EmployeesRepository;
import br.edu.tp3.repositories.EnterprisesRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class EmployeesService {
    private final EmployeesRepository employeesRepository;
    private final EnterprisesRepository enterpriseRepository;

    public List<EmployeeEntity> getAll() {
        return employeesRepository.findAll();
    }

    public EmployeeEntity getById(Long id) throws EmployeeNotFoundException {
        return employeesRepository.findById(id).orElseThrow(EmployeeNotFoundException::new);
    }

    public void create(String fullName, String email, Long enterpriseId) throws EnterpriseNotFoundException {
        EnterpriseEntity enterprise = enterpriseRepository.findById(enterpriseId).orElseThrow(EnterpriseNotFoundException::new);
        EmployeeEntity employee = new EmployeeEntity(fullName, email, enterprise);
        employeesRepository.save(employee);
    }

    public void update(Long id, String fullName, String email) throws EmployeeNotFoundException {
        EmployeeEntity employee = employeesRepository.findById(id).orElseThrow(EmployeeNotFoundException::new);
        employee.setFullName(fullName);
        employee.setEmail(email);
        employeesRepository.save(employee);
    }

    public void delete(Long id) throws EmployeeNotFoundException {
        EmployeeEntity employee = employeesRepository.findById(id).orElseThrow(EmployeeNotFoundException::new);
        employeesRepository.delete(employee);
    }
}
