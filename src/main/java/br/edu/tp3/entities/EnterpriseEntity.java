package br.edu.tp3.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity(name = "Enterprise")
@Table(name = "enterprises")
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of="id")
public class EnterpriseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;
    @Getter
    @Setter
    private String name;
    @OneToMany
    @JoinColumn(name = "enterprise_id")
    @Getter
    private List<CustomerEntity> customers;
    @OneToMany
    @JoinColumn(name = "enterprise_id")
    @Getter
    private List<EmployeeEntity> employees;
    @OneToMany
    @JoinColumn(name = "enterprise_id")
    @Getter
    private List<ProductEntity> products;
    @OneToMany
    @JoinColumn(name = "enterprise_id")
    @Getter
    private List<SupplierEntity> suppliers;

    public EnterpriseEntity(String name) {
        this.name = name;
    }
}
