package com.reliaquest.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for external API properties.
 * Centralizes all external API related configuration values.
 */
@Configuration
public class ExternalApiConfig {

    @Value("${external.api.employee.base-url:http://localhost:8112/api/v1/employee}")
    private String baseUrl;

    @Value("${external.api.employee.timeout:5000}")
    private int timeout;

    @Value("${external.api.employee.read-timeout:10000}")
    private int readTimeout;

    @Value("${external.api.employee.max-retries:3}")
    private int maxRetries;

    @Value("${external.api.employee.retry-delay:1000}")
    private long retryDelay;

    /**
     * Gets the base URL for the external Employee API.
     *
     * @return Base URL string
     */
    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * Gets the connection timeout in milliseconds.
     *
     * @return Connection timeout
     */
    public int getTimeout() {
        return timeout;
    }

    /**
     * Gets the read timeout in milliseconds.
     *
     * @return Read timeout
     */
    public int getReadTimeout() {
        return readTimeout;
    }

    /**
     * Gets the maximum number of retry attempts.
     *
     * @return Maximum retry count
     */
    public int getMaxRetries() {
        return maxRetries;
    }

    /**
     * Gets the delay between retry attempts in milliseconds.
     *
     * @return Retry delay
     */
    public long getRetryDelay() {
        return retryDelay;
    }
}
