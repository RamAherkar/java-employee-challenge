package com.reliaquest.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for deleting an employee.
 * Matches the DeleteMockEmployeeInput expected by the mock server.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeleteEmployeeRequest {

    @NotBlank(message = "Employee name is required")
    @JsonProperty("name")
    private String name;
}
