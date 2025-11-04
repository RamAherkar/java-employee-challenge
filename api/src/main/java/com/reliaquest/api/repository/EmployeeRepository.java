package com.reliaquest.api.repository;

import com.reliaquest.api.dto.CreateEmployeeRequest;
import com.reliaquest.api.model.Employee;
import java.util.List;

/**
 * Repository interface for Employee operations.
 * Handles communication with the external Mock Employee API.
 */
public interface EmployeeRepository {

    /**
     * Retrieves all employees from the external API.
     *
     * @return List of all employees
     */
    List<Employee> findAll();

    /**
     * Retrieves a single employee by ID from the external API.
     *
     * @param id Employee ID
     * @return Employee object if found
     */
    Employee findById(String id);

    /**
     * Creates a new employee in the external API.
     *
     * @param request Employee creation request
     * @return Created employee
     */
    Employee create(CreateEmployeeRequest request);

    /**
     * Deletes an employee by name from the external API.
     *
     * @param name Employee name
     * @return true if deletion was successful
     */
    boolean deleteByName(String name);
}
