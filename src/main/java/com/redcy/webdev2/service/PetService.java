package com.redcy.webdev2.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.redcy.webdev2.dto.CreatePetRequest;
import com.redcy.webdev2.dto.PetDTO;
import com.redcy.webdev2.dto.UpdatePetRequest;
import com.redcy.webdev2.exception.DuplicateMicrochipException;
import com.redcy.webdev2.model.Pet;
import com.redcy.webdev2.repository.PetRepository;

@Service
public class PetService {

    private final PetRepository petRepository;

    public PetService(PetRepository petRepository) {
        this.petRepository = petRepository;
    }

    public PetDTO toDTO(Pet pet) {
        return new PetDTO(
                pet.getId(),
                pet.getMicrochipNumber(),
                pet.getName(),
                pet.getSpecies(),
                pet.getBreed()
        );
    }

    public List<PetDTO> findAll() {
        return petRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    public Optional<PetDTO> findById(Long id) {
        return petRepository.findById(id).map(this::toDTO);
    }

    @Transactional
    public PetDTO create(CreatePetRequest request) {
        String microchip = requireNonBlank(request.getMicrochipNumber(), "Microchip number is required.");
        String name = requireNonBlank(request.getName(), "Pet name is required.");
        String species = requireNonBlank(request.getSpecies(), "Pet species is required.");
        String breed = trimOrNull(request.getBreed());

        if (petRepository.existsByMicrochipNumber(microchip)) {
            throw new DuplicateMicrochipException(microchip);
        }

        Pet entity = new Pet(microchip, name, species, breed);
        Pet saved = petRepository.save(entity);
        return toDTO(saved);
    }

    @Transactional
    public Optional<PetDTO> update(Long id, UpdatePetRequest request) {
        String microchip = requireNonBlank(request.getMicrochipNumber(), "Microchip number is required for PUT.");
        String name = requireNonBlank(request.getName(), "Pet name is required for PUT.");
        String species = requireNonBlank(request.getSpecies(), "Pet species is required for PUT.");
        String breed = trimOrNull(request.getBreed());

        Optional<Pet> existingOpt = petRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        if (petRepository.existsByMicrochipNumberAndIdNot(microchip, id)) {
            throw new DuplicateMicrochipException(microchip);
        }

        Pet existing = existingOpt.get();
        existing.setMicrochipNumber(microchip);
        existing.setName(name);
        existing.setSpecies(species);
        existing.setBreed(breed);
        return Optional.of(toDTO(petRepository.save(existing)));
    }

    @Transactional
    public Optional<PetDTO> patch(Long id, UpdatePetRequest request) {
        Optional<Pet> existingOpt = petRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        Pet existing = existingOpt.get();

        if (request.getMicrochipNumber() != null) {
            String microchip = requireNonBlank(request.getMicrochipNumber(), "Microchip number cannot be blank.");
            if (petRepository.existsByMicrochipNumberAndIdNot(microchip, id)) {
                throw new DuplicateMicrochipException(microchip);
            }
            existing.setMicrochipNumber(microchip);
        }
        if (request.getName() != null) {
            existing.setName(requireNonBlank(request.getName(), "Pet name cannot be blank."));
        }
        if (request.getSpecies() != null) {
            existing.setSpecies(requireNonBlank(request.getSpecies(), "Pet species cannot be blank."));
        }
        if (request.getBreed() != null) {
            existing.setBreed(trimOrNull(request.getBreed()));
        }

        return Optional.of(toDTO(petRepository.save(existing)));
    }

    @Transactional
    public boolean delete(Long id) {
        if (!petRepository.existsById(id)) {
            return false;
        }
        petRepository.deleteById(id);
        return true;
    }

    public List<PetDTO> getPetsBySpecies(String species) {
        return petRepository.findBySpeciesIgnoreCase(species).stream()
                .map(this::toDTO)
                .toList();
    }

    public List<PetDTO> searchPetsByName(String keyword) {
        return petRepository.findByNameContainingIgnoreCase(keyword).stream()
                .map(this::toDTO)
                .toList();
    }

    public List<String> getAllSpecies() {
        return petRepository.findAllSpecies();
    }

    @Transactional
    public List<PetDTO> batchRegister(List<CreatePetRequest> requests) {
        List<PetDTO> saved = new ArrayList<>();
        for (CreatePetRequest req : requests) {
            Pet entity = new Pet(
                    requireNonBlank(req.getMicrochipNumber(), "Microchip number is required."),
                    requireNonBlank(req.getName(), "Pet name is required."),
                    requireNonBlank(req.getSpecies(), "Pet species is required."),
                    trimOrNull(req.getBreed())
            );
            saved.add(toDTO(petRepository.saveAndFlush(entity)));
        }
        return saved;
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return value.trim();
    }

    private String trimOrNull(String value) {
        return value == null ? null : value.trim();
    }
}
