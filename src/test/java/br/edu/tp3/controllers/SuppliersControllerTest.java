package br.edu.tp3.controllers;

import br.edu.tp3.entities.EnterpriseEntity;
import br.edu.tp3.entities.SupplierEntity;
import br.edu.tp3.repositories.EnterprisesRepository;
import br.edu.tp3.repositories.SuppliersRepository;
import br.edu.tp3.requests.SupplierCreateRequest;
import br.edu.tp3.requests.SupplierUpdateRequest;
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
class SuppliersControllerTest {
    @Autowired
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private EnterprisesRepository enterpriseRepository;
    @Autowired
    private SuppliersRepository suppliersRepository;

    private EnterpriseEntity enterprise;
    private SupplierEntity supplier;

    private String testEmail = "supplierTest@test.com.br";

    @BeforeEach
    public void setUp() {
        suppliersRepository.deleteAll();
        enterpriseRepository.deleteAll();

        enterprise = new EnterpriseEntity("Enterprise 1");
        enterpriseRepository.save(enterprise);

        supplier = new SupplierEntity("Supplier 1", "supplier1@test.com.br", "Ladeira da gloria, 26", enterprise);
        suppliersRepository.save(supplier);
    }

    @AfterEach
    public void tearDown() {
        suppliersRepository.deleteAll();
        enterpriseRepository.deleteAll();
    }

    @Test
    public void testGetAll() throws Exception {
        mockMvc.perform(get("/suppliers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(supplier.getId()))
                .andExpect(jsonPath("$[0].name").value(supplier.getName()))
                .andExpect(jsonPath("$[0].email").value(supplier.getEmail()))
                .andExpect(jsonPath("$[0].address").value(supplier.getAddress()))
                .andExpect(jsonPath("$[0].enterpriseId").value(enterprise.getId()))
                .andExpect(jsonPath("$[0].enterpriseName").value(enterprise.getName()));
    }

    @Test
    public void testGetById() throws Exception {
        mockMvc.perform(get("/suppliers/{id}", supplier.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(supplier.getId()))
                .andExpect(jsonPath("$.name").value(supplier.getName()))
                .andExpect(jsonPath("$.email").value(supplier.getEmail()))
                .andExpect(jsonPath("$.address").value(supplier.getAddress()))
                .andExpect(jsonPath("$.enterpriseId").value(enterprise.getId()))
                .andExpect(jsonPath("$.enterpriseName").value(enterprise.getName()));
    }

    @Test
    public void testGetById_NotFound() throws Exception {
        mockMvc.perform(get("/suppliers/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testCreate() throws Exception {
        var request = new SupplierCreateRequest("Supplier 2", testEmail, "New Address, 123", enterprise.getId());

        assertEquals(1, suppliersRepository.count());

        mockMvc.perform(post("/suppliers")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        assertEquals(2, suppliersRepository.count());

        SupplierEntity createdSupplier = suppliersRepository.findAll().getLast();

        assertEquals(request.name(), createdSupplier.getName());
        assertEquals(testEmail, createdSupplier.getEmail());
        assertEquals(request.address(), createdSupplier.getAddress());
        assertEquals(enterprise.getId(), createdSupplier .getEnterpriseId());
    }

    @Test
    public void testCreate_withInvalidName() throws Exception {
        var request = new SupplierCreateRequest("", testEmail, "New Address, 123", enterprise.getId());

        assertEquals(1, suppliersRepository.count());

        mockMvc.perform(post("/suppliers")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(1, suppliersRepository.count());
    }

    @Test
    public void testCreate_withInvalidEmail() throws Exception {
        var request = new SupplierCreateRequest("Supplier 2", "invalid-email", "New Address, 123", enterprise.getId());

        assertEquals(1, suppliersRepository.count());

        mockMvc.perform(post("/suppliers")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(1, suppliersRepository.count());
    }

    @Test
    public void testCreate_withInvalidAddress() throws Exception {
        var request = new SupplierCreateRequest("Supplier 2", testEmail, "", enterprise.getId());

        assertEquals(1, suppliersRepository.count());

        mockMvc.perform(post("/suppliers")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(1, suppliersRepository.count());
    }

    @Test
    public void testCreate_withInvalidEnterpriseId() throws Exception {
        var request = new SupplierCreateRequest("Supplier 2", testEmail, "New Address, 123", 999L);

        assertEquals(1, suppliersRepository.count());

        mockMvc.perform(post("/suppliers")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(1, suppliersRepository.count());
    }

    @Test
    public void testUpdate() throws Exception {
        var request = new SupplierUpdateRequest("Updated Supplier", testEmail, "Updated Address, 456");

        mockMvc.perform(put("/suppliers/{id}", supplier.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        SupplierEntity updatedSupplier = suppliersRepository.findById(supplier.getId()).orElseThrow();

        assertEquals(request.name(), updatedSupplier.getName());
        assertEquals(testEmail, updatedSupplier.getEmail());
        assertEquals(request.address(), updatedSupplier.getAddress());
    }

    @Test
    public void testUpdate_NotFound() throws Exception {
        var request = new SupplierUpdateRequest("Updated Supplier", testEmail, "Updated Address, 456");

        mockMvc.perform(put("/suppliers/{id}", 999L)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testUpdate_withInvalidName() throws Exception {
        var request = new SupplierUpdateRequest("", testEmail, "Updated Address, 456");

        mockMvc.perform(put("/suppliers/{id}", supplier.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        SupplierEntity updatedSupplier = suppliersRepository.findById(supplier.getId()).orElseThrow();

        assertNotEquals(request.name(), updatedSupplier.getName());
        assertNotEquals(testEmail, updatedSupplier.getEmail());
        assertNotEquals(request.address(), updatedSupplier.getAddress());
    }

    @Test
    public void testUpdate_withInvalidEmail() throws Exception {
        var request = new SupplierUpdateRequest("Updated Supplier", "invalid-email", "Updated Address, 456");

        mockMvc.perform(put("/suppliers/{id}", supplier.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        SupplierEntity updatedSupplier = suppliersRepository.findById(supplier.getId()).orElseThrow();

        assertNotEquals(request.name(), updatedSupplier.getName());
        assertNotEquals("invalid-email", updatedSupplier.getEmail());
        assertNotEquals(request.address(), updatedSupplier.getAddress());
    }

    @Test
    public void testUpdate_withInvalidAddress() throws Exception {
        var request = new SupplierUpdateRequest("Updated Supplier", testEmail, "");

        mockMvc.perform(put("/suppliers/{id}", supplier.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        SupplierEntity updatedSupplier = suppliersRepository.findById(supplier.getId()).orElseThrow();

        assertNotEquals(request.name(), updatedSupplier.getName());
        assertNotEquals(testEmail, updatedSupplier.getEmail());
        assertNotEquals(request.address(), updatedSupplier.getAddress());
    }

    @Test
    public void testDelete() throws Exception {
        assertEquals(1, suppliersRepository.count());

        mockMvc.perform(delete("/suppliers/{id}", supplier.getId()))
                .andExpect(status().isOk());

        assertEquals(0, suppliersRepository.count());
    }

    @Test
    public void testDelete_NotFound() throws Exception {
        assertEquals(1, suppliersRepository.count());

        mockMvc.perform(delete("/suppliers/{id}", 999L))
                .andExpect(status().isNotFound());

        assertEquals(1, suppliersRepository.count());
    }
}