package com.redcy.webdev2.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redcy.webdev2.model.Employee;
import com.redcy.webdev2.repository.EmployeeRepository;

@Service
public class EmployeeQueryService {

    private final EmployeeRepository employeeRepository;

    public EmployeeQueryService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // Non-transactional read: accessing employee.getDepartment().getName() after this returns triggers LazyInitializationException
    public Employee findEmployeeDetached(Long id) {
        return employeeRepository.findById(id).orElseThrow();
    }

    // Fix A: Keep the Hibernate session open with @Transactional so the LAZY proxy initializes on demand (2 SQL queries)
    @Transactional(readOnly = true)
    public String getDepartmentNameTransactional(Long id) {
        Employee employee = employeeRepository.findById(id).orElseThrow();
        return employee.getDepartment().getName();
    }

    // Fix B1: Explicit JPQL JOIN FETCH loads Employee + Department in a single SQL query (1 SQL query)
    public Employee findEmployeeWithDepartmentJoinFetch(Long id) {
        return employeeRepository.findByIdWithDepartment(id).orElseThrow();
    }

    // Fix B2: @EntityGraph loads Employee + Department in a single SQL query (1 SQL query)
    public Employee findEmployeeWithDepartmentEntityGraph(Long id) {
        return employeeRepository.findWithGraphById(id).orElseThrow();
    }
}
