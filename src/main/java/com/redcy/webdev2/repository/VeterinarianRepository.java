package com.redcy.webdev2.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.redcy.webdev2.model.Veterinarian;

import jakarta.persistence.LockModeType;

public interface VeterinarianRepository extends JpaRepository<Veterinarian, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Veterinarian v WHERE v.id = :id")
    Optional<Veterinarian> findByIdForUpdate(@Param("id") Long id);
}
