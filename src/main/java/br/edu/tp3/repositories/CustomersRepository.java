package br.edu.tp3.repositories;

import br.edu.tp3.entities.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomersRepository extends JpaRepository<CustomerEntity, Long> {

}
