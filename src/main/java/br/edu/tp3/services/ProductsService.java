package br.edu.tp3.services;

import br.edu.tp3.entities.ProductEntity;
import br.edu.tp3.exceptions.EnterpriseNotFoundException;
import br.edu.tp3.exceptions.ProductNotFoundException;
import br.edu.tp3.repositories.EnterprisesRepository;
import br.edu.tp3.repositories.ProductsRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ProductsService {
    private final ProductsRepository productsRepository;
    private final EnterprisesRepository enterprisesRepository;

    public List<ProductEntity> getAll() {
        return productsRepository.findAll();
    }

    public ProductEntity getById(Long id) throws ProductNotFoundException {
        return productsRepository.findById(id).orElseThrow(ProductNotFoundException::new);
    }

    public void create(String name, double price, Long enterpriseId) throws EnterpriseNotFoundException {
        var enterprise = enterprisesRepository.findById(enterpriseId).orElseThrow(EnterpriseNotFoundException::new);
        var product = new ProductEntity(name, price, enterprise);
        productsRepository.save(product);
    }

    public void update(Long id, String newName, double newPrice) throws ProductNotFoundException {
        var product = productsRepository.findById(id).orElseThrow(ProductNotFoundException::new);
        product.setName(newName);
        product.setPrice(newPrice);
        productsRepository.save(product);
    }

    public void delete(Long id) throws ProductNotFoundException {
        var product = productsRepository.findById(id).orElseThrow(ProductNotFoundException::new);
        productsRepository.delete(product);
    }
}
