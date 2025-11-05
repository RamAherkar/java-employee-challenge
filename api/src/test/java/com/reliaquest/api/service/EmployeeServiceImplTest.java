package com.reliaquest.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.reliaquest.api.config.ExternalApiConfig;
import com.reliaquest.api.constants.ErrorCode;
import com.reliaquest.api.dto.ApiResponse;
import com.reliaquest.api.dto.CreateEmployeeRequest;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.ExternalApiException;
import com.reliaquest.api.model.Employee;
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
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeService Unit Tests")
class EmployeeServiceImplTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private ExternalApiConfig apiConfig;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private static final String BASE_URL = "http://localhost:8112/api/v1/employee";
    private Employee employee1;
    private Employee employee2;
    private Employee employee3;
    private List<Employee> employeeList;

    @BeforeEach
    void setUp() {
        lenient().when(apiConfig.getBaseUrl()).thenReturn(BASE_URL);
        lenient().when(apiConfig.getMaxRetries()).thenReturn(3);
        lenient().when(apiConfig.getRetryDelay()).thenReturn(100L);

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
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeeList);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = ResponseEntity.ok(apiResponse);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        List<Employee> result = employeeService.getAllEmployees();

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(restTemplate, times(1))
                .exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("getAllEmployees - should return empty list when no employees")
    void getAllEmployees_Empty() {
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>();
        apiResponse.setData(Collections.emptyList());
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = ResponseEntity.ok(apiResponse);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        List<Employee> result = employeeService.getAllEmployees();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(restTemplate, times(1))
                .exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("searchEmployeesByName - should find employees by name substring")
    void searchEmployeesByName_Success() {
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeeList);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = ResponseEntity.ok(apiResponse);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        List<Employee> result = employeeService.searchEmployeesByName("John");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(e -> e.getName().contains("John")));
    }

    @Test
    @DisplayName("searchEmployeesByName - should be case insensitive")
    void searchEmployeesByName_CaseInsensitive() {
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeeList);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = ResponseEntity.ok(apiResponse);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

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
        verify(restTemplate, never())
                .exchange(anyString(), any(HttpMethod.class), any(), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("getEmployeeById - should return employee when found")
    void getEmployeeById_Success() {
        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(employee1);
        ResponseEntity<ApiResponse<Employee>> responseEntity = ResponseEntity.ok(apiResponse);

        when(restTemplate.exchange(
                        eq(BASE_URL + "/1"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        Employee result = employeeService.getEmployeeById("1");

        assertNotNull(result);
        assertEquals("1", result.getId());
        assertEquals("John Doe", result.getName());
        verify(restTemplate, times(1))
                .exchange(eq(BASE_URL + "/1"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("getEmployeeById - should throw exception when ID is blank")
    void getEmployeeById_BlankId() {
        EmployeeNotFoundException exception =
                assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeById(""));

        assertTrue(exception.getMessage().contains("Employee ID cannot be empty"));
        verify(restTemplate, never())
                .exchange(anyString(), any(HttpMethod.class), any(), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("getEmployeeById - should throw exception when employee not found")
    void getEmployeeById_NotFound() {
        when(restTemplate.exchange(
                        eq(BASE_URL + "/999"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, null, null));

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.getEmployeeById("999"));

        assertEquals(ErrorCode.EMPLOYEE_NOT_FOUND, exception.getErrorCode());
        verify(restTemplate, times(1))
                .exchange(eq(BASE_URL + "/999"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("getHighestSalary - should return highest salary")
    void getHighestSalary_Success() {
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeeList);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = ResponseEntity.ok(apiResponse);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        Integer result = employeeService.getHighestSalary();

        assertEquals(120000, result);
    }

    @Test
    @DisplayName("getHighestSalary - should handle null salaries and empty list")
    void getHighestSalary_NullSalariesAndEmpty() {
        Employee employeeWithNullSalary =
                Employee.builder().id("4").name("Test").age(25).title("Intern").build();
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>();
        apiResponse.setData(Arrays.asList(employee1, employeeWithNullSalary));
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = ResponseEntity.ok(apiResponse);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        Integer result = employeeService.getHighestSalary();
        assertEquals(75000, result);

        // Test empty list
        apiResponse.setData(Collections.emptyList());
        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);
        Integer emptyResult = employeeService.getHighestSalary();
        assertEquals(0, emptyResult);
    }

    @Test
    @DisplayName("getTopTenHighestEarningEmployeeNames - should return top earners")
    void getTopTenHighestEarningEmployeeNames_Success() {
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>();
        apiResponse.setData(employeeList);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = ResponseEntity.ok(apiResponse);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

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
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>();
        apiResponse.setData(Arrays.asList(employee1, employeeWithNulls, employee2));
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = ResponseEntity.ok(apiResponse);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();
        assertEquals(2, result.size()); // Only employees with both name and salary

        // Test empty list
        apiResponse.setData(Collections.emptyList());
        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);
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

        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(createdEmployee);
        ResponseEntity<ApiResponse<Employee>> responseEntity = ResponseEntity.ok(apiResponse);

        when(restTemplate.exchange(
                        eq(BASE_URL),
                        eq(HttpMethod.POST),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        Employee result = employeeService.createEmployee(request);

        assertNotNull(result);
        assertEquals("4", result.getId());
        assertEquals("New Employee", result.getName());
        verify(restTemplate, times(1))
                .exchange(
                        eq(BASE_URL),
                        eq(HttpMethod.POST),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("createEmployee - should throw exception when request is null")
    void createEmployee_NullRequest() {
        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.createEmployee(null));

        assertEquals(ErrorCode.INVALID_INPUT, exception.getErrorCode());
        assertTrue(exception.getMessage().contains("cannot be null"));
        verify(restTemplate, never())
                .exchange(anyString(), any(HttpMethod.class), any(), any(ParameterizedTypeReference.class));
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

        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(null);
        ResponseEntity<ApiResponse<Employee>> responseEntity = ResponseEntity.ok(apiResponse);

        when(restTemplate.exchange(
                        eq(BASE_URL),
                        eq(HttpMethod.POST),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.createEmployee(request));

        assertEquals(ErrorCode.CREATE_FAILED, exception.getErrorCode());
        verify(restTemplate, times(1))
                .exchange(
                        eq(BASE_URL),
                        eq(HttpMethod.POST),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("deleteEmployeeById - should delete employee successfully")
    void deleteEmployeeById_Success() {
        // Mock GET call to fetch employee
        ApiResponse<Employee> getApiResponse = new ApiResponse<>();
        getApiResponse.setData(employee1);
        ResponseEntity<ApiResponse<Employee>> getResponseEntity = ResponseEntity.ok(getApiResponse);

        when(restTemplate.exchange(
                        eq(BASE_URL + "/1"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(getResponseEntity);

        // Mock DELETE call
        ApiResponse<Boolean> deleteApiResponse = new ApiResponse<>();
        deleteApiResponse.setData(true);
        ResponseEntity<ApiResponse<Boolean>> deleteResponseEntity = ResponseEntity.ok(deleteApiResponse);

        when(restTemplate.exchange(
                        eq(BASE_URL),
                        eq(HttpMethod.DELETE),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(deleteResponseEntity);

        String result = employeeService.deleteEmployeeById("1");

        assertEquals("John Doe", result);
        verify(restTemplate, times(1))
                .exchange(eq(BASE_URL + "/1"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
        verify(restTemplate, times(1))
                .exchange(
                        eq(BASE_URL),
                        eq(HttpMethod.DELETE),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("deleteEmployeeById - should throw exception when ID is blank")
    void deleteEmployeeById_BlankId() {
        EmployeeNotFoundException exception =
                assertThrows(EmployeeNotFoundException.class, () -> employeeService.deleteEmployeeById(""));

        assertTrue(exception.getMessage().contains("Employee ID cannot be empty"));
        verify(restTemplate, never())
                .exchange(anyString(), any(HttpMethod.class), any(), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("deleteEmployeeById - should throw exception when employee not found")
    void deleteEmployeeById_NotFound() {
        when(restTemplate.exchange(
                        eq(BASE_URL + "/999"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, null, null));

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.deleteEmployeeById("999"));

        assertEquals(ErrorCode.EMPLOYEE_NOT_FOUND, exception.getErrorCode());
        verify(restTemplate, times(1))
                .exchange(eq(BASE_URL + "/999"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
        verify(restTemplate, never())
                .exchange(eq(BASE_URL), eq(HttpMethod.DELETE), any(), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("deleteEmployeeById - should throw exception when deletion fails")
    void deleteEmployeeById_DeletionFails() {
        // Mock GET call
        ApiResponse<Employee> getApiResponse = new ApiResponse<>();
        getApiResponse.setData(employee1);
        ResponseEntity<ApiResponse<Employee>> getResponseEntity = ResponseEntity.ok(getApiResponse);

        when(restTemplate.exchange(
                        eq(BASE_URL + "/1"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(getResponseEntity);

        // Mock DELETE call returning false
        ApiResponse<Boolean> deleteApiResponse = new ApiResponse<>();
        deleteApiResponse.setData(false);
        ResponseEntity<ApiResponse<Boolean>> deleteResponseEntity = ResponseEntity.ok(deleteApiResponse);

        when(restTemplate.exchange(
                        eq(BASE_URL),
                        eq(HttpMethod.DELETE),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(deleteResponseEntity);

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.deleteEmployeeById("1"));

        assertEquals(ErrorCode.DELETE_FAILED, exception.getErrorCode());
        verify(restTemplate, times(1))
                .exchange(eq(BASE_URL + "/1"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
        verify(restTemplate, times(1))
                .exchange(
                        eq(BASE_URL),
                        eq(HttpMethod.DELETE),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("Should handle HTTP 500 server error")
    void testHttpServerError() {
        when(apiConfig.getBaseUrl()).thenReturn(BASE_URL);
        when(apiConfig.getMaxRetries()).thenReturn(0);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new org.springframework.web.client.HttpServerErrorException(
                        HttpStatus.INTERNAL_SERVER_ERROR, "Server Error"));

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.getAllEmployees());

        assertEquals(ErrorCode.EXTERNAL_API_UNAVAILABLE, exception.getErrorCode());
        assertEquals(500, exception.getHttpStatusCode());
    }

    @Test
    @DisplayName("Should handle HTTP 503 service unavailable")
    void testHttp503ServiceUnavailable() {
        when(apiConfig.getBaseUrl()).thenReturn(BASE_URL);
        when(apiConfig.getMaxRetries()).thenReturn(0);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new org.springframework.web.client.HttpServerErrorException(
                        HttpStatus.SERVICE_UNAVAILABLE, "Service Unavailable"));

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.getAllEmployees());

        assertEquals(ErrorCode.EXTERNAL_API_UNAVAILABLE, exception.getErrorCode());
        assertEquals(503, exception.getHttpStatusCode());
    }

    @Test
    @DisplayName("Should handle HTTP 502 bad gateway")
    void testHttp502BadGateway() {
        when(apiConfig.getBaseUrl()).thenReturn(BASE_URL);
        when(apiConfig.getMaxRetries()).thenReturn(0);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new org.springframework.web.client.HttpServerErrorException(
                        HttpStatus.BAD_GATEWAY, "Bad Gateway"));

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.getAllEmployees());

        assertEquals(ErrorCode.EXTERNAL_API_UNAVAILABLE, exception.getErrorCode());
    }

    @Test
    @DisplayName("Should handle HTTP 504 gateway timeout")
    void testHttp504GatewayTimeout() {
        when(apiConfig.getBaseUrl()).thenReturn(BASE_URL);
        when(apiConfig.getMaxRetries()).thenReturn(0);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new org.springframework.web.client.HttpServerErrorException(
                        HttpStatus.GATEWAY_TIMEOUT, "Gateway Timeout"));

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.getAllEmployees());

        assertEquals(ErrorCode.EXTERNAL_API_TIMEOUT, exception.getErrorCode());
    }

    @Test
    @DisplayName("Should handle HTTP 400 bad request")
    void testHttp400BadRequest() {
        when(apiConfig.getBaseUrl()).thenReturn(BASE_URL);
        when(apiConfig.getMaxRetries()).thenReturn(0);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Bad Request"));

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.getAllEmployees());

        assertEquals(ErrorCode.EXTERNAL_API_ERROR, exception.getErrorCode());
    }

    @Test
    @DisplayName("Should handle HTTP 401 unauthorized")
    void testHttp401Unauthorized() {
        when(apiConfig.getBaseUrl()).thenReturn(BASE_URL);
        when(apiConfig.getMaxRetries()).thenReturn(0);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.UNAUTHORIZED, "Unauthorized"));

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.getAllEmployees());

        assertEquals(ErrorCode.EXTERNAL_API_ERROR, exception.getErrorCode());
    }

    @Test
    @DisplayName("Should handle HTTP 403 forbidden")
    void testHttp403Forbidden() {
        when(apiConfig.getBaseUrl()).thenReturn(BASE_URL);
        when(apiConfig.getMaxRetries()).thenReturn(0);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.FORBIDDEN, "Forbidden"));

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.getAllEmployees());

        assertEquals(ErrorCode.EXTERNAL_API_ERROR, exception.getErrorCode());
    }

    @Test
    @DisplayName("Should handle resource access exception (timeout)")
    void testResourceAccessException() {
        when(apiConfig.getBaseUrl()).thenReturn(BASE_URL);
        when(apiConfig.getMaxRetries()).thenReturn(0);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new org.springframework.web.client.ResourceAccessException("Connection timeout"));

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeService.getAllEmployees());

        assertEquals(ErrorCode.EXTERNAL_API_TIMEOUT, exception.getErrorCode());
    }
}
