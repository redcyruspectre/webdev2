package com.redcy.webdev2.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.redcy.webdev2.dto.CreatePetRequest;
import com.redcy.webdev2.dto.PetDTO;
import com.redcy.webdev2.dto.UpdatePetRequest;
import com.redcy.webdev2.exception.ConflictException;
import com.redcy.webdev2.exception.DuplicateMicrochipException;
import com.redcy.webdev2.exception.ResourceNotFoundException;
import com.redcy.webdev2.model.Owner;
import com.redcy.webdev2.model.Pet;
import com.redcy.webdev2.repository.AppointmentRepository;
import com.redcy.webdev2.repository.OwnerRepository;
import com.redcy.webdev2.repository.PetRepository;

@Service
public class PetService {

    public static final int MAX_PAGE_SIZE = 100;
    public static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "name", "species", "breed", "age", "microchipNumber"
    );

    private final PetRepository petRepository;
    private final OwnerRepository ownerRepository;
    private final AppointmentRepository appointmentRepository;

    public PetService(PetRepository petRepository,
                      OwnerRepository ownerRepository,
                      AppointmentRepository appointmentRepository) {
        this.petRepository = petRepository;
        this.ownerRepository = ownerRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public PetDTO toDTO(Pet pet) {
        Long ownerId = pet.getOwner() != null ? pet.getOwner().getId() : null;
        String ownerName = pet.getOwner() != null ? pet.getOwner().getFullName() : null;
        return new PetDTO(
                pet.getId(),
                pet.getMicrochipNumber(),
                pet.getName(),
                pet.getSpecies(),
                pet.getBreed(),
                pet.getAge(),
                pet.getOwnerEmail(),
                ownerId,
                ownerName
        );
    }

    @Transactional(readOnly = true)
    public Page<PetDTO> findAll(int page, int size, String sort, String direction, String species) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        String sortField = (sort == null || sort.isBlank()) ? "id" : sort.trim();
        String sortDir = (direction == null || direction.isBlank()) ? "asc" : direction.trim();
        if (sortField.contains(",")) {
            String[] parts = sortField.split(",", 2);
            sortField = parts[0].trim();
            if (parts.length > 1 && !parts[1].isBlank()) {
                sortDir = parts[1].trim();
            }
        }

        if (!ALLOWED_SORT_FIELDS.contains(sortField)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported sort field '" + sortField + "'. Allowed fields: " + ALLOWED_SORT_FIELDS);
        }

        Sort.Direction dir = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(dir, sortField));

        Page<Pet> result = (species != null && !species.isBlank())
                ? petRepository.findBySpeciesIgnoreCase(species.trim(), pageable)
                : petRepository.findAll(pageable);
        return result.map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public PetDTO findById(Long id) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet", id));
        return toDTO(pet);
    }

    @Transactional
    @PreAuthorize("hasRole('CLINIC_MANAGER')")
    public PetDTO create(CreatePetRequest request) {
        String microchip = requireNonBlank(request.getMicrochipNumber(), "Microchip number is required.");
        String name = requireNonBlank(request.getName(), "Pet name is required.");
        String species = requireNonBlank(request.getSpecies(), "Pet species is required.");

        if (petRepository.existsByMicrochipNumber(microchip)) {
            throw new DuplicateMicrochipException(microchip);
        }

        Pet entity = new Pet(microchip, name, species, trimOrNull(request.getBreed()));
        entity.setAge(request.getAge());

        Owner owner = resolveOwnerIfProvided(request.getOwnerId());
        entity.setOwner(owner);

        String email = trimOrNull(request.getOwnerEmail());
        if ((email == null || email.isBlank()) && owner != null) {
            email = owner.getEmail();
        }
        entity.setOwnerEmail(email);

        return toDTO(petRepository.save(entity));
    }

    @Transactional
    @PreAuthorize("hasRole('CLINIC_MANAGER')")
    public PetDTO update(Long id, UpdatePetRequest request) {
        String microchip = requireNonBlank(request.getMicrochipNumber(), "Microchip number is required for PUT.");
        String name = requireNonBlank(request.getName(), "Pet name is required for PUT.");
        String species = requireNonBlank(request.getSpecies(), "Pet species is required for PUT.");

        Pet existing = petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet", id));

        if (petRepository.existsByMicrochipNumberAndIdNot(microchip, id)) {
            throw new DuplicateMicrochipException(microchip);
        }

        Owner owner = resolveOwnerIfProvided(request.getOwnerId());
        existing.setMicrochipNumber(microchip);
        existing.setName(name);
        existing.setSpecies(species);
        existing.setBreed(trimOrNull(request.getBreed()));
        existing.setAge(request.getAge());
        existing.setOwner(owner);

        String email = trimOrNull(request.getOwnerEmail());
        if ((email == null || email.isBlank()) && owner != null) {
            email = owner.getEmail();
        }
        existing.setOwnerEmail(email);

        return toDTO(petRepository.save(existing));
    }

    @Transactional
    @PreAuthorize("hasRole('CLINIC_MANAGER')")
    public PetDTO patch(Long id, UpdatePetRequest request) {
        Pet existing = petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet", id));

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
        if (request.getAge() != null) {
            existing.setAge(request.getAge());
        }
        if (request.getOwnerId() != null) {
            Owner owner = resolveOwnerIfProvided(request.getOwnerId());
            existing.setOwner(owner);
            if (request.getOwnerEmail() == null && owner != null) {
                existing.setOwnerEmail(owner.getEmail());
            }
        }
        if (request.getOwnerEmail() != null) {
            existing.setOwnerEmail(trimOrNull(request.getOwnerEmail()));
        }

        return toDTO(petRepository.save(existing));
    }

    @Transactional
    @PreAuthorize("hasRole('CLINIC_MANAGER')")
    public void delete(Long id) {
        Pet existing = petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet", id));

        long scheduledCount = appointmentRepository.countByPetId(id);
        if (scheduledCount > 0) {
            throw new ConflictException(
                    "Cannot delete pet '" + existing.getName() + "' (#" + id + ") because it has "
                            + scheduledCount + " scheduled appointment(s).");
        }

        petRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public List<PetDTO> getPetsBySpecies(String species) {
        return petRepository.findBySpeciesIgnoreCase(species).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PetDTO> searchPetsByName(String keyword) {
        return petRepository.findByNameContainingIgnoreCase(keyword).stream()
                .map(this::toDTO)
                .toList();
    }

    public List<String> getAllSpecies() {
        return petRepository.findAllSpecies();
    }

    @Transactional
    @PreAuthorize("hasRole('CLINIC_MANAGER')")
    public List<PetDTO> batchRegister(List<CreatePetRequest> requests) {
        List<PetDTO> saved = new ArrayList<>();
        for (CreatePetRequest req : requests) {
            Pet entity = new Pet(
                    requireNonBlank(req.getMicrochipNumber(), "Microchip number is required."),
                    requireNonBlank(req.getName(), "Pet name is required."),
                    requireNonBlank(req.getSpecies(), "Pet species is required."),
                    trimOrNull(req.getBreed())
            );
            entity.setAge(req.getAge());
            Owner owner = resolveOwnerIfProvided(req.getOwnerId());
            entity.setOwner(owner);
            entity.setOwnerEmail(trimOrNull(req.getOwnerEmail()));
            saved.add(toDTO(petRepository.saveAndFlush(entity)));
        }
        return saved;
    }

    private Owner resolveOwnerIfProvided(Long ownerId) {
        if (ownerId == null) {
            return null;
        }
        return ownerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner", ownerId));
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
