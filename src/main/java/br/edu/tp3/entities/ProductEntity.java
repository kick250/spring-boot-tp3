package br.edu.tp3.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity(name = "Product")
@Table(name = "products")
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of="id")
public class ProductEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;
    @Getter
    @Setter
    private String name;
    @Getter
    @Setter
    private Double price;
    @ManyToOne
    @JoinColumn(name = "enterprise_id")
    private EnterpriseEntity enterprise;

    public ProductEntity(String name, double price, EnterpriseEntity enterprise) {
        this.name = name;
        this.price = price;
        this.enterprise = enterprise;
    }

    public Long getEnterpriseId() {
        return enterprise.getId();
    }

    public String getEnterpriseName() {
        return enterprise.getName();
    }
}
