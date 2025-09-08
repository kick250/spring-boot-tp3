package br.edu.tp3.controllers;

import br.edu.tp3.entities.CustomerEntity;
import br.edu.tp3.entities.EnterpriseEntity;
import br.edu.tp3.repositories.CustomersRepository;
import br.edu.tp3.repositories.EnterprisesRepository;
import br.edu.tp3.requests.CustomerCreateRequest;
import br.edu.tp3.requests.CustomerUpdateRequest;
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
class CustomersControllerTest {
    @Autowired
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private EnterprisesRepository enterpriseRepository;
    @Autowired
    private CustomersRepository customersRepository;

    private EnterpriseEntity enterprise;
    private CustomerEntity customer;

    @BeforeEach
    public void setUp() {
        customersRepository.deleteAll();
        enterpriseRepository.deleteAll();

        enterprise = new EnterpriseEntity("Enterprise 1");
        enterpriseRepository.save(enterprise);

        customer = new CustomerEntity("Customer 1", "custumer1@test.com.br", enterprise);
        customersRepository.save(customer);
    }

    @AfterEach
    public void tearDown() {
        customersRepository.deleteAll();
        enterpriseRepository.deleteAll();
    }

    @Test
    public void testGetAll() throws Exception {
        mockMvc.perform(get("/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(customer.getId()))
                .andExpect(jsonPath("$[0].fullName").value(customer.getFullName()))
                .andExpect(jsonPath("$[0].email").value(customer.getEmail()))
                .andExpect(jsonPath("$[0].enterpriseId").value(enterprise.getId()))
                .andExpect(jsonPath("$[0].enterpriseName").value(enterprise.getName()));
    }

    @Test
    public void testGetById() throws Exception {
        mockMvc.perform(get("/customers/{id}", customer.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(customer.getId()))
                .andExpect(jsonPath("$.fullName").value(customer.getFullName()))
                .andExpect(jsonPath("$.email").value(customer.getEmail()))
                .andExpect(jsonPath("$.enterpriseId").value(enterprise.getId()))
                .andExpect(jsonPath("$.enterpriseName").value(enterprise.getName()));
    }

    @Test
    public void testGetById_NotFound() throws Exception {
        mockMvc.perform(get("/customers/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testCreate() throws Exception {
        var request = new CustomerCreateRequest("New Customer 2", "new.customer2@test.com.br", enterprise.getId());

        assertEquals(1, customersRepository.count());

        mockMvc.perform(post("/customers")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        assertEquals(2, customersRepository.count());

        var createdCustomer = customersRepository.findAll().getLast();
        assertEquals("New Customer 2", createdCustomer.getFullName());
        assertEquals("new.customer2@test.com.br", createdCustomer.getEmail());
        assertEquals(enterprise.getId(), createdCustomer.getEnterpriseId());
    }

    @Test
    public void testCreate_withInvalidFullName() throws Exception {
        var request = new CustomerCreateRequest("", "new.customer2@test.com.br", enterprise.getId());

        assertEquals(1, customersRepository.count());

        mockMvc.perform(post("/customers")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(1, customersRepository.count());
    }

    @Test
    public void testCreate_withInvalidEmail() throws Exception {
        var request = new CustomerCreateRequest("New Customer 2", "invalid-email", enterprise.getId());

        assertEquals(1, customersRepository.count());

        mockMvc.perform(post("/customers")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(1, customersRepository.count());
    }

    @Test
    public void testCreate_withNonExistingEnterprise() throws Exception {
        var request = new CustomerCreateRequest("New Customer 2", "new.customer2@test.com.br", 999L);

        assertEquals(1, customersRepository.count());

        mockMvc.perform(post("/customers")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(1, customersRepository.count());
    }

    @Test
    public void testUpdate() throws Exception {
        var request = new CustomerUpdateRequest("Updated Customer", "updated.customer@test.com.br");

        mockMvc.perform(put("/customers/{id}", customer.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        var updatedCustomer = customersRepository.findById(customer.getId()).orElseThrow();

        assertEquals("Updated Customer", updatedCustomer.getFullName());
        assertEquals("updated.customer@test.com.br", updatedCustomer.getEmail());
    }

    @Test
    public void testUpdate_withInvalidFullName() throws Exception {
        var request = new CustomerUpdateRequest("", "updated.customer@test.com.br");

        mockMvc.perform(put("/customers/{id}", customer.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        var notUpdatedCustomer = customersRepository.findById(customer.getId()).orElseThrow();

        assertNotEquals("Updated Customer", notUpdatedCustomer.getFullName());
        assertNotEquals("updated.customer@test.com.br", notUpdatedCustomer.getEmail());
    }

    @Test
    public void testUpdate_withInvalidEmail() throws Exception {
        var request = new CustomerUpdateRequest("Updated Customer", "invalid-email");

        mockMvc.perform(put("/customers/{id}", customer.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        var notUpdatedCustomer = customersRepository.findById(customer.getId()).orElseThrow();

        assertNotEquals("Updated Customer", notUpdatedCustomer.getFullName());
        assertNotEquals("invalid-email", notUpdatedCustomer.getEmail());
    }

    @Test
    public void testUpdate_whenNotFound() throws Exception {
        var request = new CustomerUpdateRequest("Updated Customer", "updated.customer@test.com.br");

        mockMvc.perform(put("/customers/{id}", 999L)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testDelete() throws Exception {
        assertEquals(1, customersRepository.count());

        mockMvc.perform(delete("/customers/{id}", customer.getId()))
                .andExpect(status().isOk());

        assertEquals(0, customersRepository.count());
    }

    @Test
    public void testDelete_whenNotFound() throws Exception {
        assertEquals(1, customersRepository.count());

        mockMvc.perform(delete("/customers/{id}", 999L))
                .andExpect(status().isNotFound());

        assertEquals(1, customersRepository.count());
    }
}