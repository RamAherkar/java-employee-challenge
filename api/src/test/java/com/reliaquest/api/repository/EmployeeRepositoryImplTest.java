package com.reliaquest.api.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.reliaquest.api.config.ExternalApiConfig;
import com.reliaquest.api.constants.ErrorCode;
import com.reliaquest.api.dto.ApiResponse;
import com.reliaquest.api.dto.CreateEmployeeRequest;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.ExternalApiException;
import com.reliaquest.api.model.Employee;
import java.util.Arrays;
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
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeRepository Unit Tests")
class EmployeeRepositoryImplTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private ExternalApiConfig apiConfig;

    @InjectMocks
    private EmployeeRepositoryImpl employeeRepository;

    private Employee employee1;
    private Employee employee2;
    private static final String BASE_URL = "http://localhost:8112/api/v1/employee";

    @BeforeEach
    void setUp() {
        employee1 = Employee.builder()
                .id("1")
                .name("John Doe")
                .salary(75000)
                .age(30)
                .title("Software Engineer")
                .build();

        employee2 = Employee.builder()
                .id("2")
                .name("Jane Smith")
                .salary(95000)
                .age(35)
                .title("Senior Engineer")
                .build();

        when(apiConfig.getBaseUrl()).thenReturn(BASE_URL);
        when(apiConfig.getMaxRetries()).thenReturn(3);
        when(apiConfig.getRetryDelay()).thenReturn(100L);
    }

    @Test
    @DisplayName("findAll - should return all employees")
    void findAll_Success() {
        List<Employee> employees = Arrays.asList(employee1, employee2);
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>();
        apiResponse.setData(employees);
        apiResponse.setStatus("Success");

        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = ResponseEntity.ok(apiResponse);

        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        List<Employee> result = employeeRepository.findAll();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(restTemplate, times(1)).exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("findById - should return employee when found")
    void findById_Success() {
        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(employee1);
        ResponseEntity<ApiResponse<Employee>> responseEntity = ResponseEntity.ok(apiResponse);

        when(restTemplate.exchange(
                        eq(BASE_URL + "/1"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        Employee result = employeeRepository.findById("1");

        assertNotNull(result);
        assertEquals("1", result.getId());
        assertEquals("John Doe", result.getName());
    }

    @Test
    @DisplayName("findById - should throw ExternalApiException for 404")
    void findById_NotFound() {
        when(restTemplate.exchange(
                        eq(BASE_URL + "/999"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        assertThrows(ExternalApiException.class, () -> employeeRepository.findById("999"));
    }

    @Test
    @DisplayName("create - should create employee successfully")
    void create_Success() {
        CreateEmployeeRequest request = CreateEmployeeRequest.builder()
                .name("New Employee")
                .salary(80000)
                .age(28)
                .title("Developer")
                .build();

        Employee createdEmployee = Employee.builder()
                .id("3")
                .name("New Employee")
                .salary(80000)
                .age(28)
                .title("Developer")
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

        Employee result = employeeRepository.create(request);

        assertNotNull(result);
        assertEquals("3", result.getId());
        assertEquals("New Employee", result.getName());
    }

    @Test
    @DisplayName("create - should throw exception when creation fails")
    void create_Fails() {
        CreateEmployeeRequest request = CreateEmployeeRequest.builder()
                .name("Test")
                .salary(50000)
                .age(25)
                .title("Tester")
                .build();

        ResponseEntity<ApiResponse<Employee>> responseEntity = ResponseEntity.ok(new ApiResponse<>());

        when(restTemplate.exchange(
                        eq(BASE_URL),
                        eq(HttpMethod.POST),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeRepository.create(request));

        assertEquals(ErrorCode.CREATE_FAILED, exception.getErrorCode());
    }

    @Test
    @DisplayName("deleteByName - should delete successfully")
    void deleteByName_Success() {
        ApiResponse<Boolean> apiResponse = new ApiResponse<>();
        apiResponse.setData(true);
        ResponseEntity<ApiResponse<Boolean>> responseEntity = ResponseEntity.ok(apiResponse);

        when(restTemplate.exchange(
                        eq(BASE_URL + "/John Doe"),
                        eq(HttpMethod.DELETE),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        boolean result = employeeRepository.deleteByName("John Doe");

        assertTrue(result);
    }

    @Test
    @DisplayName("deleteByName - should return false when deletion fails")
    void deleteByName_Fails() {
        ApiResponse<Boolean> apiResponse = new ApiResponse<>();
        apiResponse.setData(false);
        ResponseEntity<ApiResponse<Boolean>> responseEntity = ResponseEntity.ok(apiResponse);

        when(restTemplate.exchange(
                        eq(BASE_URL + "/John Doe"),
                        eq(HttpMethod.DELETE),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        boolean result = employeeRepository.deleteByName("John Doe");

        assertFalse(result);
    }

    @Test
    @DisplayName("Retry - should retry on retryable errors (429/503/timeout) and succeed")
    void retry_RetryableErrors_Success() {
        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(employee1);
        ResponseEntity<ApiResponse<Employee>> responseEntity = ResponseEntity.ok(apiResponse);

        // Test 429 retry
        when(restTemplate.exchange(
                        eq(BASE_URL + "/1"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.TOO_MANY_REQUESTS))
                .thenReturn(responseEntity);

        Employee result = employeeRepository.findById("1");
        assertNotNull(result);
        verify(restTemplate, times(2)).exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class));

        reset(restTemplate);
        when(apiConfig.getBaseUrl()).thenReturn(BASE_URL);
        when(apiConfig.getMaxRetries()).thenReturn(3);
        when(apiConfig.getRetryDelay()).thenReturn(100L);
        
        when(restTemplate.exchange(
                        eq(BASE_URL + "/1"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new ResourceAccessException("Timeout"))
                .thenReturn(responseEntity);

        Employee timeoutResult = employeeRepository.findById("1");
        assertNotNull(timeoutResult);
        verify(restTemplate, times(2)).exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("Retry - should throw exception after max retries on 429")
    void retry_TooManyRequests_MaxRetriesExceeded() {
        when(restTemplate.exchange(
                        eq(BASE_URL + "/1"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.TOO_MANY_REQUESTS));

        ExternalApiException exception =
                assertThrows(ExternalApiException.class, () -> employeeRepository.findById("1"));

        assertEquals(ErrorCode.RATE_LIMIT_EXCEEDED, exception.getErrorCode());
        verify(restTemplate, times(3)).exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("Retry - should throw exception after max retries on timeout")
    void retry_Timeout_MaxRetriesExceeded() {
        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new ResourceAccessException("Timeout"));

        ExternalApiException exception = assertThrows(ExternalApiException.class, () -> employeeRepository.findAll());

        assertEquals(ErrorCode.EXTERNAL_API_TIMEOUT, exception.getErrorCode());
        verify(restTemplate, times(3)).exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class));
    }

    @Test
    @DisplayName("Error mapping - should map HTTP errors correctly")
    void errorMapping_HttpErrors() {
        // Test 400 -> EXTERNAL_API_ERROR
        when(restTemplate.exchange(
                        eq(BASE_URL + "/1"), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.BAD_REQUEST));

        ExternalApiException exception400 =
                assertThrows(ExternalApiException.class, () -> employeeRepository.findById("1"));
        assertEquals(ErrorCode.EXTERNAL_API_ERROR, exception400.getErrorCode());

        // Test 500 -> EXTERNAL_API_UNAVAILABLE
        when(restTemplate.exchange(eq(BASE_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenThrow(new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR));

        ExternalApiException exception500 = assertThrows(ExternalApiException.class, () -> employeeRepository.findAll());
        assertEquals(ErrorCode.EXTERNAL_API_UNAVAILABLE, exception500.getErrorCode());
    }
}
