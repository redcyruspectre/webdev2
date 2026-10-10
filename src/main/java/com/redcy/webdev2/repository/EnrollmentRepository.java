package com.redcy.webdev2.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.redcy.webdev2.model.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
}
