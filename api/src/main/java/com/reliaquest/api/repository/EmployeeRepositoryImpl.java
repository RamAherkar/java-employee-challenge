package com.reliaquest.api.repository;

import com.reliaquest.api.config.ExternalApiConfig;
import com.reliaquest.api.constants.ErrorCode;
import com.reliaquest.api.dto.ApiResponse;
import com.reliaquest.api.dto.CreateEmployeeRequest;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.ExternalApiException;
import com.reliaquest.api.model.Employee;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

/**
 * Implementation of EmployeeRepository for external API communication.
 * Handles HTTP requests to the Mock Employee API with retry logic and error handling.
 */
@Repository
public class EmployeeRepositoryImpl implements EmployeeRepository {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeRepositoryImpl.class);

    private final RestTemplate restTemplate;
    private final ExternalApiConfig apiConfig;

    /**
     * Constructor for dependency injection.
     *
     * @param restTemplate RestTemplate for HTTP requests
     * @param apiConfig    External API configuration
     */
    public EmployeeRepositoryImpl(RestTemplate restTemplate, ExternalApiConfig apiConfig) {
        this.restTemplate = restTemplate;
        this.apiConfig = apiConfig;
    }

    /**
     * Retrieves all employees from the external API.
     *
     * @return List of all employees
     */
    @Override
    public List<Employee> findAll() {
        String url = apiConfig.getBaseUrl();
        ResponseEntity<ApiResponse<List<Employee>>> response = retryFailedCall(
                url, HttpMethod.GET, null, new ParameterizedTypeReference<ApiResponse<List<Employee>>>() {});
        if (response.getBody() != null && response.getBody().getData() != null) {
            return response.getBody().getData();
        }
        return Collections.emptyList();
    }

    /**
     * Retrieves a single employee by ID from the external API.
     *
     * @param id Employee ID
     * @return Employee object if found
     */
    @Override
    public Employee findById(String id) {
        String url = apiConfig.getBaseUrl() + "/" + id;
        try {
            ResponseEntity<ApiResponse<Employee>> response = retryFailedCall(
                    url, HttpMethod.GET, null, new ParameterizedTypeReference<ApiResponse<Employee>>() {});
            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            throw new EmployeeNotFoundException(id);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new EmployeeNotFoundException(id);
            }
            throw toExternalException(e);
        }
    }

    /**
     * Creates a new employee in the external API.
     *
     * @param request Employee creation request
     * @return Created employee
     */
    @Override
    public Employee create(CreateEmployeeRequest request) {
        String url = apiConfig.getBaseUrl();
        HttpEntity<CreateEmployeeRequest> entity = new HttpEntity<>(request);
        ResponseEntity<ApiResponse<Employee>> response = retryFailedCall(
                url, HttpMethod.POST, entity, new ParameterizedTypeReference<ApiResponse<Employee>>() {});
        if (response.getBody() != null && response.getBody().getData() != null) {
            return response.getBody().getData();
        }
        throw new ExternalApiException(ErrorCode.CREATE_FAILED, "Failed to create employee");
    }

    /**
     * Deletes an employee by name from the external API.
     *
     * @param name Employee name
     * @return true if deletion was successful
     */
    @Override
    public boolean deleteByName(String name) {
        String url = apiConfig.getBaseUrl() + "/" + name;
        ResponseEntity<ApiResponse<Boolean>> response = retryFailedCall(
                url, HttpMethod.DELETE, null, new ParameterizedTypeReference<ApiResponse<Boolean>>() {});
        return response.getBody() != null
                && Boolean.TRUE.equals(response.getBody().getData());
    }

    /**
     * Executes an API call with retry logic for handling rate limits.
     *
     * @param apiCall The API call to execute
     * @param <T>     Response type
     * @return Response from the API
     */
    private <T> ResponseEntity<T> retryFailedCall(
            String url, HttpMethod method, HttpEntity<?> entity, ParameterizedTypeReference<T> typeRef) {
        int attempts = 0;
        int max = apiConfig.getMaxRetries();
        long delay = apiConfig.getRetryDelay();
        while (true) {
            try {
                return restTemplate.exchange(url, method, entity, typeRef);
            } catch (HttpClientErrorException e) {
                if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS && attempts < max - 1) {
                    attempts++;
                    sleep(delay);
                    continue;
                }
                throw toExternalException(e);
            } catch (HttpServerErrorException e) {
                if (e.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE && attempts < max - 1) {
                    attempts++;
                    sleep(delay);
                    continue;
                }
                throw toExternalException(e);
            } catch (ResourceAccessException e) {
                if (attempts < max - 1) {
                    attempts++;
                    sleep(delay);
                    continue;
                }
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
            Thread.currentThread().interrupt();
            throw new ExternalApiException("Retry interrupted", ie);
        }
    }

    /**
     * Handles HTTP error responses from the external API.
     *
     * @param e  The HTTP client exception
     */
    private ExternalApiException toExternalException(HttpClientErrorException e) {
        HttpStatus status = HttpStatus.resolve(e.getStatusCode().value());
        if (status == null) status = HttpStatus.INTERNAL_SERVER_ERROR;
        return mapStatusToExternal(status);
    }

    /**
     * Handles HTTP error responses from the external API.
     *
     * @param e  The HTTP server exception
     */
    private ExternalApiException toExternalException(HttpServerErrorException e) {
        HttpStatus status = HttpStatus.resolve(e.getStatusCode().value());
        if (status == null) status = HttpStatus.INTERNAL_SERVER_ERROR;
        return mapStatusToExternal(status);
    }

    private ExternalApiException mapStatusToExternal(HttpStatus status) {
        if (status == HttpStatus.TOO_MANY_REQUESTS) {
            return new ExternalApiException(ErrorCode.RATE_LIMIT_EXCEEDED, "Rate limit exceeded", status.value());
        }
        if (status == HttpStatus.NOT_FOUND) {
            return new ExternalApiException(ErrorCode.EMPLOYEE_NOT_FOUND, "Employee not found", status.value());
        }
        if (status.is5xxServerError()) {
            if (status == HttpStatus.GATEWAY_TIMEOUT) {
                return new ExternalApiException(ErrorCode.EXTERNAL_API_TIMEOUT, "External API timeout", status.value());
            }
            return new ExternalApiException(
                    ErrorCode.EXTERNAL_API_UNAVAILABLE, "External API unavailable", status.value());
        }
        return new ExternalApiException(ErrorCode.EXTERNAL_API_ERROR, "External API error", status.value());
    }
}
