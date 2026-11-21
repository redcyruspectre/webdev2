package com.redcy.webdev2.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.redcy.webdev2.dto.CreateOwnerRequest;
import com.redcy.webdev2.dto.OwnerDTO;
import com.redcy.webdev2.dto.UpdateOwnerRequest;
import com.redcy.webdev2.exception.ConflictException;
import com.redcy.webdev2.exception.ResourceNotFoundException;
import com.redcy.webdev2.model.Owner;
import com.redcy.webdev2.repository.OwnerRepository;
import com.redcy.webdev2.repository.PetRepository;

@Service
public class OwnerService {

    private final OwnerRepository ownerRepository;
    private final PetRepository petRepository;

    public OwnerService(OwnerRepository ownerRepository, PetRepository petRepository) {
        this.ownerRepository = ownerRepository;
        this.petRepository = petRepository;
    }

    public OwnerDTO toDTO(Owner owner) {
        int count = (int) petRepository.countByOwnerId(owner.getId());
        return new OwnerDTO(
                owner.getId(),
                owner.getFullName(),
                owner.getPhone(),
                owner.getEmail(),
                count
        );
    }

    @Transactional(readOnly = true)
    public List<OwnerDTO> findAll() {
        return ownerRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public OwnerDTO findById(Long id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner", id));
        return toDTO(owner);
    }

    @Transactional
    @PreAuthorize("hasRole('CLINIC_MANAGER')")
    public OwnerDTO create(CreateOwnerRequest request) {
        String fullName = requireNonBlank(request.getFullName(), "Full name is required.");
        String phone = requireNonBlank(request.getPhone(), "Phone number is required.");
        String email = requireNonBlank(request.getEmail(), "Email is required.").toLowerCase();

        if (ownerRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An owner with email '" + email + "' already exists.");
        }

        Owner saved = ownerRepository.save(new Owner(fullName, phone, email));
        return toDTO(saved);
    }

    @Transactional
    @PreAuthorize("hasRole('CLINIC_MANAGER')")
    public OwnerDTO update(Long id, CreateOwnerRequest request) {
        Owner existing = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner", id));

        String fullName = requireNonBlank(request.getFullName(), "Full name is required for PUT.");
        String phone = requireNonBlank(request.getPhone(), "Phone number is required for PUT.");
        String email = requireNonBlank(request.getEmail(), "Email is required for PUT.").toLowerCase();

        if (ownerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("An owner with email '" + email + "' already exists.");
        }

        existing.setFullName(fullName);
        existing.setPhone(phone);
        existing.setEmail(email);
        return toDTO(ownerRepository.save(existing));
    }

    @Transactional
    @PreAuthorize("hasRole('CLINIC_MANAGER')")
    public OwnerDTO patch(Long id, UpdateOwnerRequest request) {
        Owner existing = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner", id));

        if (request.getFullName() != null) {
            existing.setFullName(requireNonBlank(request.getFullName(), "Full name cannot be blank."));
        }
        if (request.getPhone() != null) {
            existing.setPhone(requireNonBlank(request.getPhone(), "Phone number cannot be blank."));
        }
        if (request.getEmail() != null) {
            String email = requireNonBlank(request.getEmail(), "Email cannot be blank.").toLowerCase();
            if (ownerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
                throw new ConflictException("An owner with email '" + email + "' already exists.");
            }
            existing.setEmail(email);
        }

        return toDTO(ownerRepository.save(existing));
    }

    @Transactional
    @PreAuthorize("hasRole('CLINIC_MANAGER')")
    public void delete(Long id) {
        Owner existing = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner", id));

        long linkedPets = petRepository.countByOwnerId(id);
        if (linkedPets > 0) {
            throw new ConflictException(
                    "Cannot delete owner '" + existing.getFullName() + "' because they still have "
                            + linkedPets + " registered pet(s). Reassign or remove those pets first.");
        }

        ownerRepository.delete(existing);
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return value.trim();
    }
}
