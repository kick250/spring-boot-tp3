package br.edu.tp3.repositories;

import br.edu.tp3.entities.SupplierEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SuppliersRepository extends JpaRepository<SupplierEntity, Long> {
}
