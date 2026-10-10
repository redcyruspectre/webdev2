package com.redcy.webdev2.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.redcy.webdev2.model.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {
}
