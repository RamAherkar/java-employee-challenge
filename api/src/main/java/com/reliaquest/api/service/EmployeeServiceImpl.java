package com.reliaquest.api.service;

import com.reliaquest.api.config.ExternalApiConfig;
import com.reliaquest.api.constants.ApiConstants;
import com.reliaquest.api.constants.ErrorCode;
import com.reliaquest.api.dto.ApiResponse;
import com.reliaquest.api.dto.CreateEmployeeRequest;
import com.reliaquest.api.dto.DeleteEmployeeRequest;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.ExternalApiException;
import com.reliaquest.api.model.Employee;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

/**
 * Service implementation for employee operations.
 * Handles external API communication with retry logic and caching.
 */
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeServiceImpl.class);
    private final RestTemplate restTemplate;
    private final ExternalApiConfig apiConfig;

    public EmployeeServiceImpl(RestTemplate restTemplate, ExternalApiConfig apiConfig) {
        this.restTemplate = restTemplate;
        this.apiConfig = apiConfig;
    }

    @Override
    @Cacheable(value = "employees", unless = "#result == null or #result.isEmpty()")
    public List<Employee> getAllEmployees() {
        logger.debug("Fetching all employees from external API");
        String url = apiConfig.getBaseUrl();

        ResponseEntity<ApiResponse<List<Employee>>> response = executeWithRetry(
                url, HttpMethod.GET, null, new ParameterizedTypeReference<ApiResponse<List<Employee>>>() {});

        if (response.getBody() != null && response.getBody().getData() != null) {
            List<Employee> employees = response.getBody().getData();
            logger.info("Successfully fetched {} employees from external API", employees.size());
            return employees;
        }

        logger.warn("External API returned empty response for getAllEmployees");
        return Collections.emptyList();
    }

    @Override
    public List<Employee> searchEmployeesByName(String searchString) {
        if (!StringUtils.hasText(searchString)) {
            logger.debug("Empty search string provided, returning empty list");
            return Collections.emptyList();
        }

        logger.debug("Searching employees by name: '{}'", searchString);
        List<Employee> allEmployees = getAllEmployees();
        String searchLower = searchString.toLowerCase().trim();

        List<Employee> results = allEmployees.stream()
                .filter(e -> e.getName() != null && e.getName().toLowerCase().contains(searchLower))
                .collect(Collectors.toList());

        logger.info("Found {} employees matching search term '{}'", results.size(), searchString);
        return results;
    }

    @Override
    @Cacheable(value = "employeeById", key = "#id", unless = "#result == null")
    public Employee getEmployeeById(String id) {
        if (!StringUtils.hasText(id)) {
            logger.error("Attempted to get employee with empty ID");
            throw new EmployeeNotFoundException(id, "Employee ID cannot be empty");
        }

        logger.debug("Fetching employee by ID: {}", id);
        String url = apiConfig.getBaseUrl() + "/" + id;

        try {
            ResponseEntity<ApiResponse<Employee>> response = executeWithRetry(
                    url, HttpMethod.GET, null, new ParameterizedTypeReference<ApiResponse<Employee>>() {});

            if (response.getBody() != null && response.getBody().getData() != null) {
                Employee employee = response.getBody().getData();
                logger.info("Successfully fetched employee: {} (ID: {})", employee.getName(), id);
                return employee;
            }

            logger.warn("Employee not found with ID: {}", id);
            throw new EmployeeNotFoundException(id);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                logger.warn("Employee with ID {} not found in external API", id);
                throw new EmployeeNotFoundException(id);
            }
            logger.error("HTTP client error while fetching employee {}: {}", id, e.getStatusCode());
            throw mapHttpClientError(e);
        }
    }

    @Override
    public Integer getHighestSalary() {
        logger.debug("Calculating highest salary across all employees");
        List<Employee> employees = getAllEmployees();

        if (employees.isEmpty()) {
            logger.info("No employees found, returning 0 for highest salary");
            return 0;
        }

        Integer highestSalary = employees.stream()
                .filter(e -> e.getSalary() != null)
                .map(Employee::getSalary)
                .max(Comparator.naturalOrder())
                .orElse(0);

        logger.info("Highest salary calculated: {}", highestSalary);
        return highestSalary;
    }

    @Override
    public List<String> getTopTenHighestEarningEmployeeNames() {
        logger.debug("Fetching top {} highest earning employees", ApiConstants.Defaults.TOP_EARNERS_LIMIT);
        List<Employee> employees = getAllEmployees();

        if (employees.isEmpty()) {
            logger.info("No employees found, returning empty list for top earners");
            return Collections.emptyList();
        }

        List<String> topEarners = employees.stream()
                .filter(e -> e.getSalary() != null && e.getName() != null)
                .sorted(Comparator.comparing(Employee::getSalary).reversed())
                .limit(ApiConstants.Defaults.TOP_EARNERS_LIMIT)
                .map(Employee::getName)
                .collect(Collectors.toList());

        logger.info("Retrieved {} top earning employee names", topEarners.size());
        return topEarners;
    }

    @Override
    @CacheEvict(
            value = {"employees", "employeeById"},
            allEntries = true)
    public Employee createEmployee(CreateEmployeeRequest request) {
        if (request == null) {
            logger.error("Attempted to create employee with null request");
            throw new ExternalApiException(ErrorCode.INVALID_INPUT, "Request cannot be null");
        }

        logger.debug("Creating employee: {}", request.getName());
        String url = apiConfig.getBaseUrl();
        HttpEntity<CreateEmployeeRequest> entity = new HttpEntity<>(request);

        ResponseEntity<ApiResponse<Employee>> response = executeWithRetry(
                url, HttpMethod.POST, entity, new ParameterizedTypeReference<ApiResponse<Employee>>() {});

        if (response.getBody() != null && response.getBody().getData() != null) {
            Employee created = response.getBody().getData();
            logger.info("Successfully created employee: {} (ID: {})", created.getName(), created.getId());
            return created;
        }

        logger.error("Failed to create employee: {}, external API returned empty response", request.getName());
        throw new ExternalApiException(ErrorCode.CREATE_FAILED, "Failed to create employee");
    }

    @Override
    @CacheEvict(
            value = {"employees", "employeeById"},
            allEntries = true)
    public String deleteEmployeeById(String id) {
        if (!StringUtils.hasText(id)) {
            logger.error("Attempted to delete employee with empty ID");
            throw new EmployeeNotFoundException(id, "Employee ID cannot be empty");
        }

        logger.debug("Deleting employee by ID: {}", id);

        Employee employee = getEmployeeById(id);
        String name = employee.getName();
        logger.debug("Found employee to delete: {} (ID: {})", name, id);

        String url = apiConfig.getBaseUrl();
        DeleteEmployeeRequest request = new DeleteEmployeeRequest(name);
        HttpEntity<DeleteEmployeeRequest> entity = new HttpEntity<>(request);

        ResponseEntity<ApiResponse<Boolean>> response = executeWithRetry(
                url, HttpMethod.DELETE, entity, new ParameterizedTypeReference<ApiResponse<Boolean>>() {});

        boolean deleted = response.getBody() != null
                && Boolean.TRUE.equals(response.getBody().getData());
        if (!deleted) {
            logger.error("Failed to delete employee: {} (ID: {})", name, id);
            throw new ExternalApiException(ErrorCode.DELETE_FAILED, "Failed to delete employee: " + id);
        }

        logger.info("Successfully deleted employee: {} (ID: {})", name, id);
        return name;
    }

    /**
     * Executes an API call with retry logic for transient errors.
     * Retries on rate limit (429), service unavailable (503), and timeout errors.
     *
     * @param url      The API URL
     * @param method   HTTP method
     * @param entity   Request entity (can be null for GET)
     * @param typeRef  Response type reference
     * @param <T>      Response type
     * @return Response from the API
     */
    private <T> ResponseEntity<T> executeWithRetry(
            String url, HttpMethod method, HttpEntity<?> entity, ParameterizedTypeReference<T> typeRef) {
        int attempts = 0;
        int maxRetries = apiConfig.getMaxRetries();
        long retryDelay = apiConfig.getRetryDelay();

        while (true) {
            try {
                logger.debug("Executing {} request to: {} (attempt {}/{})", method, url, attempts + 1, maxRetries);
                ResponseEntity<T> response = restTemplate.exchange(url, method, entity, typeRef);
                logger.debug("Successfully executed {} request to: {}", method, url);
                return response;
            } catch (HttpClientErrorException e) {
                if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS && attempts < maxRetries - 1) {
                    attempts++;
                    logger.warn(
                            "Rate limit exceeded (429), retrying in {}ms (attempt {}/{})",
                            retryDelay,
                            attempts,
                            maxRetries);
                    sleep(retryDelay);
                    continue;
                }
                logger.error("HTTP client error during {} request to {}: {}", method, url, e.getStatusCode());
                throw mapHttpClientError(e);
            } catch (HttpServerErrorException e) {
                if (e.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE && attempts < maxRetries - 1) {
                    attempts++;
                    logger.warn(
                            "Service unavailable (503), retrying in {}ms (attempt {}/{})",
                            retryDelay,
                            attempts,
                            maxRetries);
                    sleep(retryDelay);
                    continue;
                }
                logger.error("HTTP server error during {} request to {}: {}", method, url, e.getStatusCode());
                throw mapHttpServerError(e);
            } catch (ResourceAccessException e) {
                if (attempts < maxRetries - 1) {
                    attempts++;
                    logger.warn("Request timeout, retrying in {}ms (attempt {}/{})", retryDelay, attempts, maxRetries);
                    sleep(retryDelay);
                    continue;
                }
                logger.error("Request timed out after {} attempts to: {}", maxRetries, url);
                throw new ExternalApiException(
                        ErrorCode.EXTERNAL_API_TIMEOUT,
                        "External API request timed out",
                        e,
                        HttpStatus.GATEWAY_TIMEOUT.value());
            }
        }
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ie) {
            logger.error("Retry sleep interrupted", ie);
            Thread.currentThread().interrupt();
            throw new ExternalApiException("Retry interrupted", ie);
        }
    }

    /**
     * Maps HTTP client error (4xx) to appropriate ExternalApiException.
     */
    private ExternalApiException mapHttpClientError(HttpClientErrorException e) {
        HttpStatus status = HttpStatus.resolve(e.getStatusCode().value());
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        logger.debug("Mapping HTTP client error {} to exception", status);
        return mapStatusToException(status);
    }

    /**
     * Maps HTTP server error (5xx) to appropriate ExternalApiException.
     */
    private ExternalApiException mapHttpServerError(HttpServerErrorException e) {
        HttpStatus status = HttpStatus.resolve(e.getStatusCode().value());
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        logger.debug("Mapping HTTP server error {} to exception", status);
        return mapStatusToException(status);
    }

    /**
     * Maps HTTP status code to specific error code and exception.
     */
    private ExternalApiException mapStatusToException(HttpStatus status) {
        if (status == HttpStatus.TOO_MANY_REQUESTS) {
            logger.warn("Rate limit exceeded (429)");
            return new ExternalApiException(ErrorCode.RATE_LIMIT_EXCEEDED, "Rate limit exceeded", status.value());
        }
        if (status == HttpStatus.NOT_FOUND) {
            logger.warn("Resource not found (404)");
            return new ExternalApiException(ErrorCode.EMPLOYEE_NOT_FOUND, "Employee not found", status.value());
        }
        if (status.is5xxServerError()) {
            if (status == HttpStatus.GATEWAY_TIMEOUT) {
                logger.error("Gateway timeout (504)");
                return new ExternalApiException(ErrorCode.EXTERNAL_API_TIMEOUT, "External API timeout", status.value());
            }
            logger.error("External API server error: {}", status);
            return new ExternalApiException(
                    ErrorCode.EXTERNAL_API_UNAVAILABLE, "External API unavailable", status.value());
        }
        logger.error("Unmapped HTTP error status: {}", status);
        return new ExternalApiException(ErrorCode.EXTERNAL_API_ERROR, "External API error", status.value());
    }
}
