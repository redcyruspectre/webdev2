package com.redcy.webdev2.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.redcy.webdev2.model.Veterinarian;

public interface VeterinarianRepository extends JpaRepository<Veterinarian, Long> {
}
