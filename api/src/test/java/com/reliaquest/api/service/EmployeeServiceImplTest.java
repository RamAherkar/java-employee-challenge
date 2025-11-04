package com.reliaquest.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.reliaquest.api.constants.ErrorCode;
import com.reliaquest.api.dto.CreateEmployeeRequest;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.ExternalApiException;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.repository.EmployeeRepository;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeService Unit Tests")
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee1;
    private Employee employee2;
    private Employee employee3;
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

        employee3 = Employee.builder()
                .id("3")
                .name("Bob Johnson")
                .salary(120000)
                .age(40)
                .title("Tech Lead")
                .email("bob@example.com")
                .build();

        employeeList = Arrays.asList(employee1, employee2, employee3);
    }

    @Test
    @DisplayName("getAllEmployees - should return all employees")
    void getAllEmployees_Success() {
        when(employeeRepository.findAll()).thenReturn(employeeList);

        List<Employee> result = employeeService.getAllEmployees();

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(employeeRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("getAllEmployees - should return empty list when no employees")
    void getAllEmployees_Empty() {
        when(employeeRepository.findAll()).thenReturn(Collections.emptyList());

        List<Employee> result = employeeService.getAllEmployees();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(employeeRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("searchEmployeesByName - should find employees by name substring")
    void searchEmployeesByName_Success() {
        when(employeeRepository.findAll()).thenReturn(employeeList);

        List<Employee> result = employeeService.searchEmployeesByName("John");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(e -> e.getName().contains("John")));
    }

    @Test
    @DisplayName("searchEmployeesByName - should be case insensitive")
    void searchEmployeesByName_CaseInsensitive() {
        when(employeeRepository.findAll()).thenReturn(employeeList);

        List<Employee> result = employeeService.searchEmployeesByName("JANE");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Jane Smith", result.get(0).getName());
    }

    @Test
    @DisplayName("searchEmployeesByName - should return empty list for blank search")
    void searchEmployeesByName_BlankSearch() {
        List<Employee> result = employeeService.searchEmployeesByName("");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(employeeRepository, never()).findAll();
    }

    @Test
    @DisplayName("getEmployeeById - should return employee when found")
    void getEmployeeById_Success() {
        when(employeeRepository.findById("1")).thenReturn(employee1);

        Employee result = employeeService.getEmployeeById("1");

        assertNotNull(result);
        assertEquals("1", result.getId());
        assertEquals("John Doe", result.getName());
        verify(employeeRepository, times(1)).findById("1");
    }

    @Test
    @DisplayName("getEmployeeById - should throw exception when ID is blank")
    void getEmployeeById_BlankId() {
        EmployeeNotFoundException exception =
                assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeById(""));

        assertTrue(exception.getMessage().contains("Employee ID cannot be empty"));
        verify(employeeRepository, never()).findById(anyString());
    }

    @Test
    @DisplayName("getEmployeeById - should throw exception when employee not found")
    void getEmployeeById_NotFound() {
        when(employeeRepository.findById("999")).thenReturn(null);

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeById("999"));

        verify(employeeRepository, times(1)).findById("999");
    }

    @Test
    @DisplayName("getHighestSalary - should return highest salary")
    void getHighestSalary_Success() {
        when(employeeRepository.findAll()).thenReturn(employeeList);

        Integer result = employeeService.getHighestSalary();

        assertEquals(120000, result);
    }

    @Test
    @DisplayName("getHighestSalary - should handle null salaries and empty list")
    void getHighestSalary_NullSalariesAndEmpty() {

        Employee employeeWithNullSalary =
                Employee.builder().id("4").name("Test").age(25).title("Intern").build();
        when(employeeRepository.findAll()).thenReturn(Arrays.asList(employee1, employeeWithNullSalary));

        Integer result = employeeService.getHighestSalary();
        assertEquals(75000, result);


        when(employeeRepository.findAll()).thenReturn(Collections.emptyList());
        Integer emptyResult = employeeService.getHighestSalary();
        assertEquals(0, emptyResult);
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames - should return top earners")
    void getTopTenHighestEarningEmployeeNames_Success() {
        when(employeeRepository.findAll()).thenReturn(employeeList);

        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("Bob Johnson", result.get(0)); // Highest salary
        assertEquals("Jane Smith", result.get(1));
        assertEquals("John Doe", result.get(2));
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames - should handle null names/salaries and empty list")
    void getTopTenHighestEarningEmployeeNames_EdgeCases() {

        Employee employeeWithNulls = Employee.builder().id("4").age(25).build();
        when(employeeRepository.findAll()).thenReturn(Arrays.asList(employee1, employeeWithNulls, employee2));

        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();
        assertEquals(2, result.size()); // Only employees with both name and salary


        when(employeeRepository.findAll()).thenReturn(Collections.emptyList());
        List<String> emptyResult = employeeService.getTopTenHighestEarningEmployeeNames();
        assertTrue(emptyResult.isEmpty());
    }

    @Test
    @DisplayName("createEmployee - should create employee successfully")
    void createEmployee_Success() {
        CreateEmployeeRequest request = CreateEmployeeRequest.builder()
                .name("New Employee")
                .salary(80000)
                .age(28)
                .title("Developer")
                .email("new@example.com")
                .build();

        Employee createdEmployee = Employee.builder()
                .id("4")
                .name("New Employee")
                .salary(80000)
                .age(28)
                .title("Developer")
                .email("new@example.com")
                .build();

        when(employeeRepository.create(request)).thenReturn(createdEmployee);

        Employee result = employeeService.createEmployee(request);

        assertNotNull(result);
        assertEquals("4", result.getId());
        assertEquals("New Employee", result.getName());
        verify(employeeRepository, times(1)).create(request);
    }

    @Test
    @DisplayName("createEmployee - should throw exception when request is null")
    void createEmployee_NullRequest() {
        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.createEmployee(null));

        assertEquals(ErrorCode.INVALID_INPUT, exception.getErrorCode());
        assertTrue(exception.getMessage().contains("cannot be null"));
        verify(employeeRepository, never()).create(any());
    }

    @Test
    @DisplayName("createEmployee - should throw exception when creation fails")
    void createEmployee_CreationFails() {
        CreateEmployeeRequest request = CreateEmployeeRequest.builder()
                .name("Test")
                .salary(50000)
                .age(25)
                .title("Tester")
                .build();

        when(employeeRepository.create(request)).thenReturn(null);

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.createEmployee(request));

        assertEquals(ErrorCode.CREATE_FAILED, exception.getErrorCode());
        verify(employeeRepository, times(1)).create(request);
    }

    @Test
    @DisplayName("deleteEmployeeById - should delete employee successfully")
    void deleteEmployeeById_Success() {
        when(employeeRepository.findById("1")).thenReturn(employee1);
        when(employeeRepository.deleteByName("John Doe")).thenReturn(true);

        String result = employeeService.deleteEmployeeById("1");

        assertEquals("John Doe", result);
        verify(employeeRepository, times(1)).findById("1");
        verify(employeeRepository, times(1)).deleteByName("John Doe");
    }

    @Test
    @DisplayName("deleteEmployeeById - should throw exception when ID is blank")
    void deleteEmployeeById_BlankId() {
        EmployeeNotFoundException exception =
                assertThrows(EmployeeNotFoundException.class, () -> employeeService.deleteEmployeeById(""));

        assertTrue(exception.getMessage().contains("Employee ID cannot be empty"));
        verify(employeeRepository, never()).findById(anyString());
        verify(employeeRepository, never()).deleteByName(anyString());
    }

    @Test
    @DisplayName("deleteEmployeeById - should throw exception when employee not found")
    void deleteEmployeeById_NotFound() {
        when(employeeRepository.findById("999")).thenReturn(null);

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.deleteEmployeeById("999"));

        verify(employeeRepository, times(1)).findById("999");
        verify(employeeRepository, never()).deleteByName(anyString());
    }

    @Test
    @DisplayName("deleteEmployeeById - should throw exception when deletion fails")
    void deleteEmployeeById_DeletionFails() {
        when(employeeRepository.findById("1")).thenReturn(employee1);
        when(employeeRepository.deleteByName("John Doe")).thenReturn(false);

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.deleteEmployeeById("1"));

        assertEquals(ErrorCode.DELETE_FAILED, exception.getErrorCode());
        verify(employeeRepository, times(1)).findById("1");
        verify(employeeRepository, times(1)).deleteByName("John Doe");
    }
}
