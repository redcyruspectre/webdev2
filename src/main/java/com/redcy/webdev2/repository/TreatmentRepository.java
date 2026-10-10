package com.redcy.webdev2.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.redcy.webdev2.model.Treatment;

public interface TreatmentRepository extends JpaRepository<Treatment, Long> {
}
