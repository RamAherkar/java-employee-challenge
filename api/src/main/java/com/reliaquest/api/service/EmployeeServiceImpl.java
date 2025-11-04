package com.reliaquest.api.service;

import com.reliaquest.api.constants.ApiConstants;
import com.reliaquest.api.constants.ErrorCode;
import com.reliaquest.api.dto.CreateEmployeeRequest;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.ExternalApiException;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.repository.EmployeeRepository;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Service implementation with caching for better GET performance.
 */
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeServiceImpl.class);
    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Cacheable(value = "employees", unless = "#result == null or #result.isEmpty()")
    public List<Employee> getAllEmployees() {
        logger.info("Fetching all employees (cache miss)");
        return employeeRepository.findAll();
    }

    @Override
    public List<Employee> searchEmployeesByName(String searchString) {
        if (!StringUtils.hasText(searchString)) {
            return Collections.emptyList();
        }
        List<Employee> allEmployees = getAllEmployees();
        String searchLower = searchString.toLowerCase().trim();
        return allEmployees.stream()
                .filter(e -> e.getName() != null && e.getName().toLowerCase().contains(searchLower))
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "employeeById", key = "#id", unless = "#result == null")
    public Employee getEmployeeById(String id) {
        if (!StringUtils.hasText(id)) {
            throw new EmployeeNotFoundException(id, "Employee ID cannot be empty");
        }
        Employee employee = employeeRepository.findById(id);
        if (employee == null) {
            throw new EmployeeNotFoundException(id);
        }
        return employee;
    }

    @Override
    public Integer getHighestSalary() {
        List<Employee> employees = getAllEmployees();
        if (employees.isEmpty()) {
            return 0;
        }
        return employees.stream()
                .filter(e -> e.getSalary() != null)
                .map(Employee::getSalary)
                .max(Comparator.naturalOrder())
                .orElse(0);
    }

    @Override
    public List<String> getTopTenHighestEarningEmployeeNames() {
        List<Employee> employees = getAllEmployees();
        if (employees.isEmpty()) {
            return Collections.emptyList();
        }
        return employees.stream()
                .filter(e -> e.getSalary() != null && e.getName() != null)
                .sorted(Comparator.comparing(Employee::getSalary).reversed())
                .limit(ApiConstants.Defaults.TOP_EARNERS_LIMIT)
                .map(Employee::getName)
                .collect(Collectors.toList());
    }

    @Override
    @CacheEvict(
            value = {"employees", "employeeById"},
            allEntries = true)
    public Employee createEmployee(CreateEmployeeRequest request) {
        if (request == null) {
            throw new ExternalApiException(ErrorCode.INVALID_INPUT, "Request cannot be null");
        }
        Employee created = employeeRepository.create(request);
        if (created == null) {
            throw new ExternalApiException(ErrorCode.CREATE_FAILED, "Failed to create employee");
        }
        logger.info("Created employee: {}", created.getName());
        return created;
    }

    @Override
    @CacheEvict(
            value = {"employees", "employeeById"},
            allEntries = true)
    public String deleteEmployeeById(String id) {
        if (!StringUtils.hasText(id)) {
            throw new EmployeeNotFoundException(id, "Employee ID cannot be empty");
        }
        Employee employee = employeeRepository.findById(id);
        if (employee == null) {
            throw new EmployeeNotFoundException(id);
        }
        String name = employee.getName();
        boolean deleted = employeeRepository.deleteByName(name);
        if (!deleted) {
            throw new ExternalApiException(ErrorCode.DELETE_FAILED, "Failed to delete employee: " + id);
        }
        logger.info("Deleted employee: {}", name);
        return name;
    }
}
