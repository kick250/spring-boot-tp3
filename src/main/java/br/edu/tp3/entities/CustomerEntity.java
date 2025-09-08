package br.edu.tp3.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity(name = "Customer")
@Table(name = "customers")
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of="id")
public class CustomerEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;
    @Getter
    @Setter
    private String fullName;
    @Getter
    @Setter
    private String email;
    @ManyToOne
    @JoinColumn(name = "enterprise_id")
    private EnterpriseEntity enterprise;

    public CustomerEntity(String fullName, String email, EnterpriseEntity enterprise) {
        this.fullName = fullName;
        this.email = email;
        this.enterprise = enterprise;
    }

    public Long getEnterpriseId() {
        return enterprise.getId();
    }

    public String getEnterpriseName() {
        return enterprise.getName();
    }
}
