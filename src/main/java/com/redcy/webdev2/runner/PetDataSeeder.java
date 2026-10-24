package com.redcy.webdev2.runner;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.redcy.webdev2.model.Pet;
import com.redcy.webdev2.repository.PetRepository;

@Component
@Order(1)
public class PetDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(PetDataSeeder.class);

    private final PetRepository petRepository;

    public PetDataSeeder(PetRepository petRepository) {
        this.petRepository = petRepository;
    }

    @Override
    public void run(String... args) {
        if (petRepository.count() == 0) {
            petRepository.saveAll(List.of(
                    new Pet("MC-2026-001", "Bantay", "Dog", "Aspin"),
                    new Pet("MC-2026-002", "Muning", "Cat", "Siamese"),
                    new Pet("MC-2026-003", "Bruno", "Dog", "Golden Retriever"),
                    new Pet("MC-2026-004", "Luna", "Cat", "Persian"),
                    new Pet("MC-2026-005", "Kiwi", "Bird", "Cockatiel")
            ));
        }

        List<Pet> seeded = petRepository.findAll();
        log.info("=== Lab 8 Task 1 Smoke Test: PetRepository.findAll() returned {} pet(s) ===", seeded.size());
        seeded.forEach(pet -> log.info("  {}", pet));
    }
}
