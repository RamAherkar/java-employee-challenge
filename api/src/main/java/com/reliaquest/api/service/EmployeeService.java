package com.reliaquest.api.service;

import com.reliaquest.api.dto.CreateEmployeeRequest;
import com.reliaquest.api.model.Employee;
import java.util.List;

/**
 * Service interface for Employee business logic.
 * Defines operations for employee management.
 */
public interface EmployeeService {

    /**
     * Retrieves all employees.
     *
     * @return List of all employees
     */
    List<Employee> getAllEmployees();

    /**
     * Searches for employees by name fragment.
     * Returns employees whose name contains or matches the search string.
     *
     * @param searchString The name fragment to search for
     * @return List of matching employees
     */
    List<Employee> searchEmployeesByName(String searchString);

    /**
     * Retrieves a single employee by ID.
     *
     * @param id Employee ID
     * @return Employee object
     */
    Employee getEmployeeById(String id);

    /**
     * Calculates the highest salary among all employees.
     *
     * @return Highest salary value
     */
    Integer getHighestSalary();

    /**
     * Retrieves the names of the top 10 highest earning employees.
     *
     * @return List of employee names
     */
    List<String> getTopTenHighestEarningEmployeeNames();

    /**
     * Creates a new employee.
     *
     * @param request Employee creation request
     * @return Created employee
     */
    Employee createEmployee(CreateEmployeeRequest request);

    /**
     * Deletes an employee by ID.
     *
     * @param id Employee ID
     * @return Name of the deleted employee
     */
    String deleteEmployeeById(String id);
}
