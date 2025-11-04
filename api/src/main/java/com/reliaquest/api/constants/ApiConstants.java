package com.reliaquest.api.constants;

/**
 * Constants used throughout the Employee API application.
 * Contains endpoint paths, configuration keys, and other immutable values.
 */
public final class ApiConstants {

    private ApiConstants() {
        throw new UnsupportedOperationException("Utility class - cannot be instantiated");
    }

    /**
     * External API endpoint paths for the Mock Employee Service
     */
    public static final class Endpoints {
        public static final String BASE_URL = "http://localhost:8112/api/v1/employee";
        public static final String GET_ALL_EMPLOYEES = "";
        public static final String GET_EMPLOYEE_BY_ID = "/{id}";
        public static final String CREATE_EMPLOYEE = "";
        public static final String DELETE_EMPLOYEE = "/{name}";

        private Endpoints() {
            throw new UnsupportedOperationException("Utility class - cannot be instantiated");
        }
    }

    /**
     * Configuration property keys
     */
    public static final class ConfigKeys {
        public static final String EXTERNAL_API_BASE_URL = "external.api.employee.base-url";
        public static final String EXTERNAL_API_TIMEOUT = "external.api.employee.timeout";
        public static final String EXTERNAL_API_MAX_RETRIES = "external.api.employee.max-retries";
        public static final String EXTERNAL_API_RETRY_DELAY = "external.api.employee.retry-delay";

        private ConfigKeys() {
            throw new UnsupportedOperationException("Utility class - cannot be instantiated");
        }
    }

    /**
     * Default values for configuration
     */
    public static final class Defaults {
        public static final int CONNECTION_TIMEOUT_MS = 5000;
        public static final int READ_TIMEOUT_MS = 10000;
        public static final int MAX_RETRIES = 3;
        public static final int RETRY_DELAY_MS = 1000;
        public static final int TOP_EARNERS_LIMIT = 10;

        private Defaults() {
            throw new UnsupportedOperationException("Utility class - cannot be instantiated");
        }
    }

    /**
     * HTTP Status messages
     */
    public static final class Messages {
        public static final String SUCCESS = "Successfully processed request.";
        public static final String EMPLOYEE_NOT_FOUND = "Employee not found with id: %s";
        public static final String EMPLOYEE_DELETED = "Employee deleted successfully: %s";
        public static final String EXTERNAL_API_ERROR = "Error communicating with external API";
        public static final String INVALID_INPUT = "Invalid input provided";
        public static final String RATE_LIMIT_EXCEEDED = "Rate limit exceeded, please try again later";

        private Messages() {
            throw new UnsupportedOperationException("Utility class - cannot be instantiated");
        }
    }
}
