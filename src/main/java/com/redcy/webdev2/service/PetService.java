package com.redcy.webdev2.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.redcy.webdev2.model.Pet;
import com.redcy.webdev2.repository.PetRepository;

@Service
public class PetService {

    private final PetRepository petRepository;

    public PetService(PetRepository petRepository) {
        this.petRepository = petRepository;
    }

    public Pet registerPet(Pet pet) {
        validatePet(pet);
        return petRepository.save(pet);
    }

    public List<Pet> getAllPets() {
        return petRepository.findAll();
    }

    public Pet getPetById(Long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found with id: " + id));
    }

    public Pet updatePet(Long id, Pet updated) {
        validatePet(updated);
        Pet existing = getPetById(id);
        existing.setMicrochipNumber(updated.getMicrochipNumber().trim());
        existing.setName(updated.getName().trim());
        existing.setSpecies(updated.getSpecies().trim());
        existing.setBreed(updated.getBreed() != null ? updated.getBreed().trim() : null);
        return petRepository.save(existing);
    }

    public void removePet(Long id) {
        if (!petRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found with id: " + id);
        }
        petRepository.deleteById(id);
    }

    public List<Pet> getPetsBySpecies(String species) {
        return petRepository.findBySpeciesIgnoreCase(species);
    }

    public List<Pet> searchPetsByName(String keyword) {
        return petRepository.findByNameContainingIgnoreCase(keyword);
    }

    public List<String> getAllSpecies() {
        return petRepository.findAllSpecies();
    }

    @Transactional
    public List<Pet> batchRegister(List<Pet> pets) {
        List<Pet> saved = new ArrayList<>();
        for (Pet p : pets) {
            validatePet(p);
            saved.add(petRepository.saveAndFlush(p));
        }
        return saved;
    }

    private void validatePet(Pet pet) {
        if (pet == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pet payload is required.");
        }
        if (pet.getMicrochipNumber() == null || pet.getMicrochipNumber().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Microchip number is required.");
        }
        if (pet.getName() == null || pet.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pet name is required.");
        }
        if (pet.getSpecies() == null || pet.getSpecies().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pet species is required.");
        }
    }
}
