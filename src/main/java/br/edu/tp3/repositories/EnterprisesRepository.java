package br.edu.tp3.repositories;

import br.edu.tp3.entities.EnterpriseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnterprisesRepository extends JpaRepository<EnterpriseEntity, Long> {

}
