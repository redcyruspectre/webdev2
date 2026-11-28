package com.redcy.webdev2.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.redcy.webdev2.exception.ConflictException;
import com.redcy.webdev2.model.Owner;
import com.redcy.webdev2.model.Pet;
import com.redcy.webdev2.repository.AppointmentRepository;
import com.redcy.webdev2.repository.OwnerRepository;
import com.redcy.webdev2.repository.PetRepository;

@ExtendWith(MockitoExtension.class)
class ClinicDomainServiceUnitTest {

    @Mock
    private OwnerRepository ownerRepository;

    @Mock
    private PetRepository petRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private OwnerService ownerService;

    @InjectMocks
    private PetService petService;

    @Test
    void rejectsOwnerDeletionWhenRegisteredPetsExist() {
        Owner owner = new Owner("Maria Santos", "0917-555-0101", "maria@example.com");
        owner.setId(1L);

        when(ownerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(petRepository.countByOwnerId(1L)).thenReturn(2L);

        assertThatThrownBy(() -> ownerService.delete(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("2 registered pet(s)");

        verify(ownerRepository, never()).delete(any());
    }

    @Test
    void rejectsPetDeletionWhenScheduledAppointmentsExist() {
        Pet bruno = new Pet("MC-UNIT-BRUNO", "Bruno", "Dog", "Golden Retriever");
        bruno.setId(3L);

        when(petRepository.findById(3L)).thenReturn(Optional.of(bruno));
        when(appointmentRepository.countByPetId(3L)).thenReturn(1L);

        assertThatThrownBy(() -> petService.delete(3L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("1 scheduled appointment(s)");

        verify(petRepository, never()).delete(any());
    }

    @Test
    void rejectsUnsupportedSortFieldWithBadRequestInsteadOfServerCrash() {
        assertThatThrownBy(() -> petService.findAll(0, 10, "nonExistentProperty", "asc", null))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        verify(petRepository, never()).findAll(any(org.springframework.data.domain.Pageable.class));
    }
}
