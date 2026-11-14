package com.redcy.webdev2.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.redcy.webdev2.model.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    long countByPetId(Long petId);

    boolean existsByVeterinarianIdAndAppointmentDate(Long veterinarianId, LocalDateTime appointmentDate);

    @Query("""
            SELECT a FROM Appointment a
            JOIN FETCH a.pet p
            LEFT JOIN FETCH p.owner
            JOIN FETCH a.veterinarian
            ORDER BY a.appointmentDate DESC, a.id DESC
            """)
    List<Appointment> findAllWithDetails();

    @Query("""
            SELECT a FROM Appointment a
            JOIN FETCH a.pet p
            LEFT JOIN FETCH p.owner
            JOIN FETCH a.veterinarian
            LEFT JOIN FETCH a.treatments
            WHERE a.id = :id
            """)
    Optional<Appointment> findByIdWithDetails(@Param("id") Long id);
}
