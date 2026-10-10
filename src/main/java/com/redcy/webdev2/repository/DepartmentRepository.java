package com.redcy.webdev2.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.redcy.webdev2.model.Department;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
