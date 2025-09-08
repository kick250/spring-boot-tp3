package br.edu.tp3.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity(name = "Supplier")
@Table(name = "suppliers")
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of="id")
public class SupplierEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;
    @Getter
    @Setter
    private String name;
    @Getter
    @Setter
    private String email;
    @Getter
    @Setter
    private String address;
    @ManyToOne
    @JoinColumn(name = "enterprise_id")
    private EnterpriseEntity enterprise;

    public SupplierEntity(String name, String email, String address, EnterpriseEntity enterprise) {
        this.name = name;
        this.email = email;
        this.address = address;
        this.enterprise = enterprise;
    }

    public Long getEnterpriseId() {
        return enterprise.getId();
    }

    public String getEnterpriseName() {
        return enterprise.getName();
    }
}
