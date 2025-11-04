package com.reliaquest.api.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.dto.CreateEmployeeRequest;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.ExternalApiException;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EmployeeController.class)
@DisplayName("EmployeeController Integration Tests")
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    private Employee employee1;
    private Employee employee2;
    private List<Employee> employeeList;

    @BeforeEach
    void setUp() {
        employee1 = Employee.builder()
                .id("1")
                .name("John Doe")
                .salary(75000)
                .age(30)
                .title("Software Engineer")
                .email("john@example.com")
                .build();

        employee2 = Employee.builder()
                .id("2")
                .name("Jane Smith")
                .salary(95000)
                .age(35)
                .title("Senior Engineer")
                .email("jane@example.com")
                .build();

        employeeList = Arrays.asList(employee1, employee2);
    }

    @Test
    @DisplayName("GET /api/v1/employee - should return all employees")
    void getAllEmployees_Success() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(employeeList);

        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].employee_name").value("John Doe"))
                .andExpect(jsonPath("$[1].id").value("2"));

        verify(employeeService, times(1)).getAllEmployees();
    }

    @Test
    @DisplayName("GET /api/v1/employee/search/{searchString} - should return matching employees")
    void searchEmployees_Success() throws Exception {
        when(employeeService.searchEmployeesByName("John")).thenReturn(Arrays.asList(employee1));

        mockMvc.perform(get("/api/v1/employee/search/John"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].employee_name").value("John Doe"));

        verify(employeeService, times(1)).searchEmployeesByName("John");
    }

    @Test
    @DisplayName("GET /api/v1/employee/{id} - should return employee by ID")
    void getEmployeeById_Success() throws Exception {
        when(employeeService.getEmployeeById("1")).thenReturn(employee1);

        mockMvc.perform(get("/api/v1/employee/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.employee_name").value("John Doe"))
                .andExpect(jsonPath("$.employee_salary").value(75000));

        verify(employeeService, times(1)).getEmployeeById("1");
    }

    @Test
    @DisplayName("GET /api/v1/employee/{id} - should return 404 when not found")
    void getEmployeeById_NotFound() throws Exception {
        when(employeeService.getEmployeeById("999")).thenThrow(new EmployeeNotFoundException("999"));

        mockMvc.perform(get("/api/v1/employee/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.errorCode").exists());
    }

    @Test
    @DisplayName("GET /api/v1/employee/highestSalary - should return highest salary")
    void getHighestSalary_Success() throws Exception {
        when(employeeService.getHighestSalary()).thenReturn(95000);

        mockMvc.perform(get("/api/v1/employee/highestSalary"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("95000"));

        verify(employeeService, times(1)).getHighestSalary();
    }

    @Test
    @DisplayName("GET /api/v1/employee/topTenHighestEarningEmployeeNames - should return top earners")
    void getTopTenEarners_Success() throws Exception {
        List<String> topEarners = Arrays.asList("Jane Smith", "John Doe");
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(topEarners);

        mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value("Jane Smith"))
                .andExpect(jsonPath("$[1]").value("John Doe"));

        verify(employeeService, times(1)).getTopTenHighestEarningEmployeeNames();
    }

    @Test
    @DisplayName("POST /api/v1/employee - should create employee successfully")
    void createEmployee_Success() throws Exception {
        CreateEmployeeRequest request = CreateEmployeeRequest.builder()
                .name("New Employee")
                .salary(80000)
                .age(28)
                .title("Developer")
                .email("new@example.com")
                .build();

        Employee createdEmployee = Employee.builder()
                .id("3")
                .name("New Employee")
                .salary(80000)
                .age(28)
                .title("Developer")
                .email("new@example.com")
                .build();

        when(employeeService.createEmployee(any(CreateEmployeeRequest.class))).thenReturn(createdEmployee);

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("3"))
                .andExpect(jsonPath("$.employee_name").value("New Employee"));

        verify(employeeService, times(1)).createEmployee(any(CreateEmployeeRequest.class));
    }

    @Test
    @DisplayName("POST /api/v1/employee - should return 400 for validation errors")
    void createEmployee_ValidationErrors() throws Exception {
        CreateEmployeeRequest requestMissingName = CreateEmployeeRequest.builder()
                .salary(80000)
                .age(28)
                .title("Developer")
                .build();

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestMissingName)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.errorCode").exists());

        verify(employeeService, never()).createEmployee(any());
    }

    @Test
    @DisplayName("DELETE /api/v1/employee/{id} - should delete employee successfully")
    void deleteEmployee_Success() throws Exception {
        when(employeeService.deleteEmployeeById("1")).thenReturn("John Doe");

        mockMvc.perform(delete("/api/v1/employee/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("John Doe"));

        verify(employeeService, times(1)).deleteEmployeeById("1");
    }

    @Test
    @DisplayName("DELETE /api/v1/employee/{id} - should return 404 when employee not found")
    void deleteEmployee_NotFound() throws Exception {
        when(employeeService.deleteEmployeeById("999")).thenThrow(new EmployeeNotFoundException("999"));

        mockMvc.perform(delete("/api/v1/employee/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.errorCode").exists());
    }

    @Test
    @DisplayName("External API error - should return appropriate status")
    void externalApiError_Handling() throws Exception {
        when(employeeService.getAllEmployees()).thenThrow(new ExternalApiException("External API error"));

        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().is5xxServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.errorCode").exists());
    }
}
