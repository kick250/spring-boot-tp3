package br.edu.tp3.controllers;

import br.edu.tp3.entities.EnterpriseEntity;
import br.edu.tp3.entities.ProductEntity;
import br.edu.tp3.repositories.EnterprisesRepository;
import br.edu.tp3.repositories.ProductsRepository;
import br.edu.tp3.requests.ProductCreateRequest;
import br.edu.tp3.requests.ProductUpdateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductsControllerTest {
    @Autowired
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private EnterprisesRepository enterpriseRepository;
    @Autowired
    private ProductsRepository productsRepository;

    private EnterpriseEntity enterprise;
    private ProductEntity product;

    @BeforeEach
    public void setUp() {
        productsRepository.deleteAll();
        enterpriseRepository.deleteAll();

        enterprise = new EnterpriseEntity("Enterprise 1");
        enterpriseRepository.save(enterprise);

        product = new ProductEntity("Product 1", 199.0, enterprise);
        productsRepository.save(product);
    }

    @AfterEach
    public void tearDown() {
        productsRepository.deleteAll();
        enterpriseRepository.deleteAll();
    }

    @Test
    public void testGetAll() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(product.getId()))
                .andExpect(jsonPath("$[0].name").value(product.getName()))
                .andExpect(jsonPath("$[0].price").value(product.getPrice()))
                .andExpect(jsonPath("$[0].enterpriseId").value(enterprise.getId()))
                .andExpect(jsonPath("$[0].enterpriseName").value(enterprise.getName()));
    }

    @Test
    public void testGetById() throws Exception {
        mockMvc.perform(get("/products/{id}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(product.getId()))
                .andExpect(jsonPath("$.name").value(product.getName()))
                .andExpect(jsonPath("$.price").value(product.getPrice()))
                .andExpect(jsonPath("$.enterpriseId").value(enterprise.getId()))
                .andExpect(jsonPath("$.enterpriseName").value(enterprise.getName()));
    }

    @Test
    public void testGetById_NotFound() throws Exception {
        mockMvc.perform(get("/products/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testCreate() throws Exception {
        var request = new ProductCreateRequest("Product 2", 299.0, enterprise.getId());

        assertEquals(1, productsRepository.count());

        mockMvc.perform(post("/products")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        assertEquals(2, productsRepository.count());

        var createdProduct = productsRepository.findAll().getLast();
        assertEquals(request.name(), createdProduct.getName());
        assertEquals(request.price(), createdProduct.getPrice());
        assertEquals(request.enterpriseId(), createdProduct.getEnterpriseId());
    }

    @Test
    public void testCreate_withInvalidName() throws Exception {
        var request = new ProductCreateRequest("", 299.0, enterprise.getId());

        assertEquals(1, productsRepository.count());

        mockMvc.perform(post("/products")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(1, productsRepository.count());
    }

    @Test
    public void testCreate_withInvalidPrice() throws Exception {
        var request = new ProductCreateRequest("Product 2", -10.0, enterprise.getId());

        assertEquals(1, productsRepository.count());

        mockMvc.perform(post("/products")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(1, productsRepository.count());
    }

    @Test
    public void testCreate_withNonExistentEnterprise() throws Exception {
        var request = new ProductCreateRequest("Product 2", 299.0, 999L);

        assertEquals(1, productsRepository.count());

        mockMvc.perform(post("/products")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(1, productsRepository.count());
    }

    @Test
    public void testUpdate() throws Exception {
        var request = new ProductUpdateRequest("Updated Product", 299.0);

        mockMvc.perform(put("/products/{id}", product.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        var updatedProduct = productsRepository.findById(product.getId()).orElseThrow();

        assertEquals(request.name(), updatedProduct.getName());
        assertEquals(request.price(), updatedProduct.getPrice());
    }

    @Test
    public void testUpdate_NotFound() throws Exception {
        var request = new ProductUpdateRequest("Updated Product", 299.0);

        mockMvc.perform(put("/products/{id}", 999L)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testUpdate_withInvalidName() throws Exception {
        var request = new ProductUpdateRequest("", 299.0);

        mockMvc.perform(put("/products/{id}", product.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        var unchangedProduct = productsRepository.findById(product.getId()).orElseThrow();

        assertNotEquals(request.name(), unchangedProduct.getName());
        assertNotEquals(request.price(), unchangedProduct.getPrice());
    }

    @Test
    public void testUpdate_withInvalidPrice() throws Exception {
        var request = new ProductUpdateRequest("Updated Product", -10.0);

        mockMvc.perform(put("/products/{id}", product.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        var unchangedProduct = productsRepository.findById(product.getId()).orElseThrow();

        assertNotEquals(request.name(), unchangedProduct.getName());
        assertNotEquals(request.price(), unchangedProduct.getPrice());
    }

    @Test
    public void testDelete() throws Exception {
        assertEquals(1, productsRepository.count());

        mockMvc.perform(delete("/products/{id}", product.getId()))
                .andExpect(status().isOk());

        assertEquals(0, productsRepository.count());
    }

    @Test
    public void testDelete_NotFound() throws Exception {
        assertEquals(1, productsRepository.count());

        mockMvc.perform(delete("/products/{id}", 999L))
                .andExpect(status().isNotFound());

        assertEquals(1, productsRepository.count());
    }
}