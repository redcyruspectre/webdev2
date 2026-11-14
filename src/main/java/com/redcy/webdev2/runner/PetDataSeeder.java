package com.redcy.webdev2.runner;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.redcy.webdev2.model.Appointment;
import com.redcy.webdev2.model.Owner;
import com.redcy.webdev2.model.Pet;
import com.redcy.webdev2.model.Veterinarian;
import com.redcy.webdev2.repository.AppointmentRepository;
import com.redcy.webdev2.repository.OwnerRepository;
import com.redcy.webdev2.repository.PetRepository;
import com.redcy.webdev2.repository.VeterinarianRepository;

@Component
@Order(1)
public class PetDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(PetDataSeeder.class);

    private final PetRepository petRepository;
    private final OwnerRepository ownerRepository;
    private final VeterinarianRepository veterinarianRepository;
    private final AppointmentRepository appointmentRepository;

    public PetDataSeeder(PetRepository petRepository,
                         OwnerRepository ownerRepository,
                         VeterinarianRepository veterinarianRepository,
                         AppointmentRepository appointmentRepository) {
        this.petRepository = petRepository;
        this.ownerRepository = ownerRepository;
        this.veterinarianRepository = veterinarianRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Pet bruno = null;
        if (petRepository.count() == 0) {
            Owner maria = ownerRepository.save(new Owner("Maria Santos", "0917-555-0101", "maria.santos@example.com"));
            Owner carlos = ownerRepository.save(new Owner("Carlos Mendoza", "0918-555-0102", "carlos.mendoza@example.com"));
            Owner anna = ownerRepository.save(new Owner("Anna Reyes", "0919-555-0103", "anna.reyes@example.com"));

            Pet p1 = new Pet("MC-2026-001", "Bantay", "Dog", "Aspin");
            p1.setAge(4);
            p1.setOwnerEmail(maria.getEmail());
            p1.setOwner(maria);

            Pet p2 = new Pet("MC-2026-002", "Muning", "Cat", "Siamese");
            p2.setAge(2);
            p2.setOwnerEmail(maria.getEmail());
            p2.setOwner(maria);

            Pet p3 = new Pet("MC-2026-003", "Bruno", "Dog", "Golden Retriever");
            p3.setAge(5);
            p3.setOwnerEmail(carlos.getEmail());
            p3.setOwner(carlos);

            Pet p4 = new Pet("MC-2026-004", "Luna", "Cat", "Persian");
            p4.setAge(3);
            p4.setOwnerEmail(anna.getEmail());
            p4.setOwner(anna);

            Pet p5 = new Pet("MC-2026-005", "Kiwi", "Bird", "Cockatiel");
            p5.setAge(1);
            p5.setOwnerEmail(anna.getEmail());
            p5.setOwner(anna);

            List<Pet> savedPets = petRepository.saveAll(List.of(p1, p2, p3, p4, p5));
            bruno = savedPets.get(2);
        }

        if (veterinarianRepository.count() == 0) {
            Veterinarian drElena = veterinarianRepository.save(
                    new Veterinarian("Dr. Elena Cruz", "VET-SEED-101", "Small Animal Medicine",
                            3, new BigDecimal("650.00")));
            veterinarianRepository.save(
                    new Veterinarian("Dr. Marco Villanueva", "VET-SEED-102", "Veterinary Surgery",
                            2, new BigDecimal("900.00")));

            if (bruno != null && appointmentRepository.count() == 0) {
                appointmentRepository.save(new Appointment(
                        LocalDateTime.of(2026, 11, 18, 10, 0),
                        "Annual rabies booster and checkup",
                        "SCHEDULED",
                        bruno,
                        drElena,
                        drElena.getConsultationFee()
                ));
            }
        }

        log.info("=== VetClinic Seed Ready: {} pet(s), {} owner(s), {} vet(s), {} appointment(s) ===",
                petRepository.count(), ownerRepository.count(),
                veterinarianRepository.count(), appointmentRepository.count());
    }
}
