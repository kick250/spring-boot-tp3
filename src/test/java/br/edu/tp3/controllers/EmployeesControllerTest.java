package br.edu.tp3.controllers;

import br.edu.tp3.entities.EmployeeEntity;
import br.edu.tp3.entities.EnterpriseEntity;
import br.edu.tp3.repositories.EmployeesRepository;
import br.edu.tp3.repositories.EnterprisesRepository;
import br.edu.tp3.requests.EmployeeCreateRequest;
import br.edu.tp3.requests.EmployeeUpdateRequest;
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
class EmployeesControllerTest {
    @Autowired
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private EnterprisesRepository enterpriseRepository;
    @Autowired
    private EmployeesRepository employeesRepository;

    private EnterpriseEntity enterprise;
    private EmployeeEntity employee;

    @BeforeEach
    public void setUp() {
        employeesRepository.deleteAll();
        enterpriseRepository.deleteAll();

        enterprise = new EnterpriseEntity("Enterprise 1");
        enterpriseRepository.save(enterprise);

        employee = new EmployeeEntity("Employee 1", "employee1@test.com.br", enterprise);
        employeesRepository.save(employee);
    }

    @AfterEach
    public void tearDown() {
        employeesRepository.deleteAll();
        enterpriseRepository.deleteAll();
    }

    @Test
    public void testGetAll() throws Exception {
        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(employee.getId()))
                .andExpect(jsonPath("$[0].fullName").value(employee.getFullName()))
                .andExpect(jsonPath("$[0].email").value(employee.getEmail()))
                .andExpect(jsonPath("$[0].enterpriseId").value(enterprise.getId()))
                .andExpect(jsonPath("$[0].enterpriseName").value(enterprise.getName()));
    }

    @Test
    public void testGetById() throws Exception {
        mockMvc.perform(get("/employees/{id}", employee.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(employee.getId()))
                .andExpect(jsonPath("$.fullName").value(employee.getFullName()))
                .andExpect(jsonPath("$.email").value(employee.getEmail()))
                .andExpect(jsonPath("$.enterpriseId").value(enterprise.getId()))
                .andExpect(jsonPath("$.enterpriseName").value(enterprise.getName()));
    }

    @Test
    public void testeGetById_whenNotFound() throws Exception {
        mockMvc.perform(get("/employees/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testCreate() throws Exception {
        var request = new EmployeeCreateRequest("New Employee 2", "new.employee2@test.com.br", enterprise.getId());

        assertEquals(1, employeesRepository.count());

        mockMvc.perform(post("/employees")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        assertEquals(2, employeesRepository.count());

        var createdEmployee = employeesRepository.findAll().getLast();

        assertEquals("New Employee 2", createdEmployee.getFullName());
        assertEquals("new.employee2@test.com.br", createdEmployee.getEmail());
        assertEquals(enterprise.getId(), createdEmployee.getEnterpriseId());
    }

    @Test
    public void testCreate_withInvalidFullName() throws Exception {
        var request = new EmployeeCreateRequest("", "new.employee2@test.com.br", enterprise.getId());

        assertEquals(1, employeesRepository.count());

        mockMvc.perform(post("/employees")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(1, employeesRepository.count());
    }

    @Test
    public void testCreate_withInvalidEmail() throws Exception {
        var request = new EmployeeCreateRequest("New Employee 2", "new-employee2", enterprise.getId());

        assertEquals(1, employeesRepository.count());

        mockMvc.perform(post("/employees")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(1, employeesRepository.count());
    }

    @Test
    public void testCreate_withNonExistentEnterprise() throws Exception {
        var request = new EmployeeCreateRequest("New Employee 2", "new.employee2@test.com.br", 999L);

        assertEquals(1, employeesRepository.count());

        mockMvc.perform(post("/employees")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(1, employeesRepository.count());
    }

    @Test
    public void testUpdate() throws Exception {
        var request = new EmployeeUpdateRequest("Updated Employee 1", "updated.employee1@test.com.br");

        mockMvc.perform(put("/employees/{id}", employee.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        var updatedEmployee = employeesRepository.findById(employee.getId()).orElseThrow();

        assertEquals(request.fullName(), updatedEmployee.getFullName());
        assertEquals(request.email(), updatedEmployee.getEmail());
    }

    @Test
    public void testUpdate_whenNotFound() throws Exception {
        var request = new EmployeeUpdateRequest("Updated Employee 1", "updated.employee1@test.com.br");

        mockMvc.perform(put("/employees/{id}", 999L)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testUpdate_withInvalidFullName() throws Exception {
        var request = new EmployeeUpdateRequest("", "updated.employee1@test.com.br");

        mockMvc.perform(put("/employees/{id}", employee.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        var updatedEmployee = employeesRepository.findById(employee.getId()).orElseThrow();

        assertNotEquals(request.fullName(), updatedEmployee.getFullName());
        assertNotEquals(request.email(), updatedEmployee.getEmail());
    }

    @Test
    public void testUpdate_withInvalidEmail() throws Exception {
        var request = new EmployeeUpdateRequest("Updated Employee 1", "updated-employee1");

        mockMvc.perform(put("/employees/{id}", employee.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        var updatedEmployee = employeesRepository.findById(employee.getId()).orElseThrow();

        assertNotEquals(request.fullName(), updatedEmployee.getFullName());
        assertNotEquals(request.email(), updatedEmployee.getEmail());
    }

    @Test
    public void testDelete() throws Exception {
        assertEquals(1, employeesRepository.count());

        mockMvc.perform(delete("/employees/{id}", employee.getId()))
                .andExpect(status().isOk());

        assertEquals(0, employeesRepository.count());
    }

    @Test
    public void testDelete_whenNotFound() throws Exception {
        assertEquals(1, employeesRepository.count());

        mockMvc.perform(delete("/employees/{id}", 999L))
                .andExpect(status().isNotFound());

        assertEquals(1, employeesRepository.count());
    }
}