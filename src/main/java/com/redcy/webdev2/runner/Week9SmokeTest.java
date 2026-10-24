package com.redcy.webdev2.runner;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.redcy.webdev2.model.Appointment;
import com.redcy.webdev2.model.Owner;
import com.redcy.webdev2.model.Pet;
import com.redcy.webdev2.model.Treatment;
import com.redcy.webdev2.model.Veterinarian;
import com.redcy.webdev2.repository.AppointmentRepository;
import com.redcy.webdev2.repository.OwnerRepository;
import com.redcy.webdev2.repository.TreatmentRepository;
import com.redcy.webdev2.repository.VeterinarianRepository;

@Component
@Order(2)
public class Week9SmokeTest implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(Week9SmokeTest.class);

    private final OwnerRepository ownerRepository;
    private final VeterinarianRepository veterinarianRepository;
    private final TreatmentRepository treatmentRepository;
    private final AppointmentRepository appointmentRepository;

    public Week9SmokeTest(OwnerRepository ownerRepository,
                          VeterinarianRepository veterinarianRepository,
                          TreatmentRepository treatmentRepository,
                          AppointmentRepository appointmentRepository) {
        this.ownerRepository = ownerRepository;
        this.veterinarianRepository = veterinarianRepository;
        this.treatmentRepository = treatmentRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public void run(String... args) {
        if (ownerRepository.count() > 0) {
            return;
        }

        Owner owner = new Owner("Elena Cruz", "0917-555-0199", "elena.cruz@example.com");
        Pet pet = new Pet("MC-2026-W9-01", "Mochi", "Cat", "British Shorthair");
        owner.addPet(pet);
        Owner savedOwner = ownerRepository.saveAndFlush(owner);

        Veterinarian vet = veterinarianRepository.saveAndFlush(
                new Veterinarian("Dr. Clara Reyes", "PRC-VET-77210", "Feline Medicine"));

        Treatment deworm = treatmentRepository.saveAndFlush(
                new Treatment("TRT-DEW", "Deworming", new BigDecimal("350.00")));
        Treatment exam = treatmentRepository.saveAndFlush(
                new Treatment("TRT-EXM", "Physical Exam", new BigDecimal("450.00")));

        Appointment appt = new Appointment(
                LocalDateTime.of(2026, 10, 12, 14, 0),
                "Routine checkup and deworming",
                "SCHEDULED",
                savedOwner.getPets().get(0),
                vet
        );
        appt.addTreatment(deworm);
        appt.addTreatment(exam);
        Appointment savedAppt = appointmentRepository.saveAndFlush(appt);

        appointmentRepository.findByIdWithDetails(savedAppt.getId()).ifPresent(loaded ->
                log.info("[WEEK9_SMOKE_TEST] Appointment id={} owner={} pet={} vet={} treatments={}",
                        loaded.getId(),
                        loaded.getPet().getOwner().getFullName(),
                        loaded.getPet().getName(),
                        loaded.getVeterinarian().getFullName(),
                        loaded.getTreatments().stream().map(Treatment::getCode).toList())
        );
    }
}
