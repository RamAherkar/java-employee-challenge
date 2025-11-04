package com.reliaquest.api.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Domain model representing an Employee entity.
 * This model aligns with the external Mock Employee API structure.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Employee {

    /**
     * Unique identifier for the employee
     */
    @JsonProperty("id")
    private String id;

    /**
     * Full name of the employee
     */
    @JsonProperty("employee_name")
    private String name;

    /**
     * Annual salary of the employee
     */
    @JsonProperty("employee_salary")
    private Integer salary;

    /**
     * Age of the employee
     */
    @JsonProperty("employee_age")
    private Integer age;

    /**
     * Job title of the employee
     */
    @JsonProperty("employee_title")
    private String title;

    /**
     * Email address of the employee
     */
    @JsonProperty("employee_email")
    private String email;
}
