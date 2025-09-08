package br.edu.tp3.controllers;

import br.edu.tp3.entities.EnterpriseEntity;
import br.edu.tp3.repositories.EnterprisesRepository;
import br.edu.tp3.requests.EnterpriseCreateRequest;
import br.edu.tp3.requests.EnterpriseUpdateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EnterprisesControllerTest {
    @Autowired
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private EnterprisesRepository enterpriseRepository;

    private EnterpriseEntity enterprise1;
    private EnterpriseEntity enterprise2;
    private EnterpriseEntity enterprise3;

    @BeforeEach
    public void setUp() {
        enterpriseRepository.deleteAll();

        enterprise1 = new EnterpriseEntity("Enterprise 1");
        enterprise2 = new EnterpriseEntity("Enterprise 2");
        enterprise3 = new EnterpriseEntity("Enterprise 3");

        enterpriseRepository.save(enterprise1);
        enterpriseRepository.save(enterprise2);
        enterpriseRepository.save(enterprise3);
    }

    @AfterEach
    public void tearDown() {
        enterpriseRepository.deleteAll();
    }

    @Test
    public void testGetAll() throws Exception {
        mockMvc.perform(get("/enterprises")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(enterprise1.getId()))
                .andExpect(jsonPath("$[0].name").value("Enterprise 1"))
                .andExpect(jsonPath("$[1].id").value(enterprise2.getId()))
                .andExpect(jsonPath("$[1].name").value("Enterprise 2"))
                .andExpect(jsonPath("$[2].id").value(enterprise3.getId()))
                .andExpect(jsonPath("$[2].name").value("Enterprise 3"));
    }

    @Test
    public void testGetById() throws Exception {
        mockMvc.perform(get("/enterprises/{id}", enterprise2.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(enterprise2.getId()))
                .andExpect(jsonPath("$.name").value("Enterprise 2"));
    }

    @Test
    public void testGetById_NotFound() throws Exception {
        mockMvc.perform(get("/enterprises/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testCreate() throws Exception {
        var body = new EnterpriseCreateRequest("New Enterprise 4");

        assertEquals(3, enterpriseRepository.count());

        mockMvc.perform(post("/enterprises")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated());

        assertEquals(4, enterpriseRepository.count());

        var createdEnterprise = enterpriseRepository.findAll().getLast();
        assertEquals("New Enterprise 4", createdEnterprise.getName());
    }

    @Test
    public void testCreate_withInvalidName() throws Exception {
        var body = new EnterpriseCreateRequest("");

        assertEquals(3, enterpriseRepository.count());

        mockMvc.perform(post("/enterprises")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());

        assertEquals(3, enterpriseRepository.count());
    }

    @Test
    public void testUpdate() throws Exception {
        var body = new EnterpriseUpdateRequest("Updated Enterprise 1");

        mockMvc.perform(put("/enterprises/{id}", enterprise1.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk());

        var updatedEnterprise = enterpriseRepository.findById(enterprise1.getId()).orElseThrow();
        assertEquals("Updated Enterprise 1", updatedEnterprise.getName());
    }

    @Test
    public void testUpdate_NotFound() throws Exception {
        var body = new EnterpriseUpdateRequest("Updated Enterprise 999");

        mockMvc.perform(put("/enterprises/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testUpdate_withInvalidName() throws Exception {
        var body = new EnterpriseUpdateRequest("");

        mockMvc.perform(put("/enterprises/{id}", enterprise1.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testDelete() throws Exception {
        assertEquals(3, enterpriseRepository.count());

        mockMvc.perform(delete("/enterprises/{id}", enterprise3.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        assertEquals(2, enterpriseRepository.count());
        assertFalse(enterpriseRepository.findById(enterprise3.getId()).isPresent());
    }

    @Test
    public void testDelete_NotFound() throws Exception {
        assertEquals(3, enterpriseRepository.count());

        mockMvc.perform(delete("/enterprises/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        assertEquals(3, enterpriseRepository.count());
    }
}