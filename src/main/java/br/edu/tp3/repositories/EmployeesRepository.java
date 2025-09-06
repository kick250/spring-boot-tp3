package br.edu.tp3.repositories;

import br.edu.tp3.entities.EmployeeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeesRepository extends JpaRepository<EmployeeEntity, Long> {
}
