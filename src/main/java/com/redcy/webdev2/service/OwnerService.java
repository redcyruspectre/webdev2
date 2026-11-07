package com.redcy.webdev2.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redcy.webdev2.dto.OwnerDTO;
import com.redcy.webdev2.exception.ResourceNotFoundException;
import com.redcy.webdev2.model.Owner;
import com.redcy.webdev2.repository.OwnerRepository;

@Service
public class OwnerService {

    private final OwnerRepository ownerRepository;

    public OwnerService(OwnerRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }

    public OwnerDTO toDTO(Owner owner) {
        int count = owner.getPets() != null ? owner.getPets().size() : 0;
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
}
