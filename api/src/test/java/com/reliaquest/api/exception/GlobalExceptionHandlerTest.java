package com.reliaquest.api.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.reliaquest.api.constants.ErrorCode;
import com.reliaquest.api.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.client.ResourceAccessException;

@ExtendWith(MockitoExtension.class)
@DisplayName("GlobalExceptionHandler Unit Tests")
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler exceptionHandler;

    @Mock
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        when(request.getRequestURI()).thenReturn("/api/v1/employee");
    }

    @Test
    @DisplayName("handleEmployeeNotFoundException - should return 404 NOT_FOUND")
    void handleEmployeeNotFoundException() {
        EmployeeNotFoundException ex = new EmployeeNotFoundException("123");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleEmployeeNotFoundException(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getErrorCode()).isEqualTo(ErrorCode.EMPLOYEE_NOT_FOUND.getCode());
        assertThat(response.getBody().getMessage()).contains("Employee not found with id: 123");
    }

    @Test
    @DisplayName("handleExternalApiException - RATE_LIMIT_EXCEEDED - should return 429")
    void handleExternalApiException_RateLimitExceeded() {
        ExternalApiException ex = new ExternalApiException(ErrorCode.RATE_LIMIT_EXCEEDED, "Rate limit exceeded");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleExternalApiException(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getErrorCode()).isEqualTo(ErrorCode.RATE_LIMIT_EXCEEDED.getCode());
    }

    @Test
    @DisplayName("handleExternalApiException - EXTERNAL_API_UNAVAILABLE - should return 503")
    void handleExternalApiException_Unavailable() {
        ExternalApiException ex = new ExternalApiException(ErrorCode.EXTERNAL_API_UNAVAILABLE, "Service unavailable");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleExternalApiException(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getErrorCode()).isEqualTo(ErrorCode.EXTERNAL_API_UNAVAILABLE.getCode());
    }

    @Test
    @DisplayName("handleExternalApiException - EXTERNAL_API_TIMEOUT - should return 504")
    void handleExternalApiException_Timeout() {
        ExternalApiException ex = new ExternalApiException(ErrorCode.EXTERNAL_API_TIMEOUT, "Gateway timeout");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleExternalApiException(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.GATEWAY_TIMEOUT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getErrorCode()).isEqualTo(ErrorCode.EXTERNAL_API_TIMEOUT.getCode());
    }

    @Test
    @DisplayName("handleExternalApiException - EXTERNAL_API_ERROR - should return 502")
    void handleExternalApiException_Error() {
        ExternalApiException ex = new ExternalApiException(ErrorCode.EXTERNAL_API_ERROR, "API error");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleExternalApiException(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getErrorCode()).isEqualTo(ErrorCode.EXTERNAL_API_ERROR.getCode());
    }

    @Test
    @DisplayName("handleExternalApiException - other error codes - should return 500")
    void handleExternalApiException_OtherErrorCodes() {
        ExternalApiException ex = new ExternalApiException(ErrorCode.CREATE_FAILED, "Create failed");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleExternalApiException(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getErrorCode()).isEqualTo(ErrorCode.CREATE_FAILED.getCode());
    }

    @Test
    @DisplayName("handleMethodArgumentNotValid - should return 400 BAD_REQUEST with field errors")
    void handleValidationException() {
        FieldError fieldError = new FieldError("createEmployeeRequest", "name", "must not be blank");
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleMethodArgumentNotValid(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getErrorCode()).isEqualTo(ErrorCode.VALIDATION_FAILED.getCode());
        assertThat(response.getBody().getMessage()).contains("Validation failed");
    }

    @Test
    @DisplayName("handleGenericException - should return 500 INTERNAL_SERVER_ERROR")
    void handleGlobalException() {
        Exception ex = new RuntimeException("Unexpected error occurred");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleGenericException(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getErrorCode()).isEqualTo(ErrorCode.INTERNAL_SERVER_ERROR.getCode());
        assertThat(response.getBody().getMessage()).contains("An unexpected error occurred");
    }

    @Test
    @DisplayName("handleConstraintViolation - should return 400 BAD_REQUEST with constraint violations")
    void handleConstraintViolationException() {
        ConstraintViolation<?> violation = mock(ConstraintViolation.class);
        Path propertyPath = mock(Path.class);
        when(propertyPath.toString()).thenReturn("name");
        when(violation.getPropertyPath()).thenReturn(propertyPath);
        when(violation.getMessage()).thenReturn("must not be blank");

        Set<ConstraintViolation<?>> violations = Set.of(violation);
        ConstraintViolationException ex = new ConstraintViolationException("Validation failed", violations);

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleConstraintViolation(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getErrorCode()).isEqualTo(ErrorCode.VALIDATION_FAILED.getCode());
        assertThat(response.getBody().getMessage()).contains("Constraint validation failed");
    }

    @Test
    @DisplayName("handleResourceAccessException - should return 504 GATEWAY_TIMEOUT")
    void handleResourceAccessExceptionTimeout() {
        ResourceAccessException ex = new ResourceAccessException("Connection timeout");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleResourceAccessException(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.GATEWAY_TIMEOUT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getErrorCode()).isEqualTo(ErrorCode.EXTERNAL_API_TIMEOUT.getCode());
        assertThat(response.getBody().getMessage()).contains("External API request timed out");
    }
}
