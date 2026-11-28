package com.redcy.webdev2.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.redcy.webdev2.dto.AppointmentDTO;
import com.redcy.webdev2.dto.BookAppointmentRequest;
import com.redcy.webdev2.exception.ConflictException;
import com.redcy.webdev2.model.Appointment;
import com.redcy.webdev2.model.Owner;
import com.redcy.webdev2.model.Pet;
import com.redcy.webdev2.model.Veterinarian;
import com.redcy.webdev2.repository.AppointmentRepository;
import com.redcy.webdev2.repository.PetRepository;
import com.redcy.webdev2.repository.VeterinarianRepository;

@ExtendWith(MockitoExtension.class)
class AppointmentWorkflowServiceUnitTest {

    @Mock
    private VeterinarianRepository veterinarianRepository;

    @Mock
    private PetRepository petRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private AppointmentWorkflowService workflowService;

    @Test
    void rejectsBookingWhenVeterinarianHasNoRemainingSlots() {
        Veterinarian fullVet = new Veterinarian("Dr. Elena Cruz", "VET-101", "Small Animal", 0, new BigDecimal("650.00"));
        fullVet.setId(1L);
        Pet pet = new Pet("MC-UNIT-1", "Bantay", "Dog", "Aspin");
        pet.setId(1L);

        when(veterinarianRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(fullVet));
        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));

        BookAppointmentRequest req = new BookAppointmentRequest(
                1L, 1L, LocalDateTime.of(2026, 11, 25, 9, 0), "Annual checkup");

        assertThatThrownBy(() -> workflowService.bookAppointment(req))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("no remaining appointment slots");

        verify(veterinarianRepository, never()).saveAndFlush(any());
        verify(appointmentRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsBookingWhenDuplicateSlotDetectedAfterFirstWrite() {
        Veterinarian vet = new Veterinarian("Dr. Elena Cruz", "VET-101", "Small Animal", 3, new BigDecimal("650.00"));
        vet.setId(1L);
        Pet pet = new Pet("MC-UNIT-2", "Muning", "Cat", "Siamese");
        pet.setId(2L);
        LocalDateTime slot = LocalDateTime.of(2026, 11, 25, 10, 0);

        when(veterinarianRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(vet));
        when(petRepository.findById(2L)).thenReturn(Optional.of(pet));
        when(veterinarianRepository.saveAndFlush(vet)).thenReturn(vet);
        when(appointmentRepository.existsByVeterinarianIdAndAppointmentDate(1L, slot)).thenReturn(true);

        BookAppointmentRequest req = new BookAppointmentRequest(2L, 1L, slot, "Duplicate slot test");

        assertThatThrownBy(() -> workflowService.bookAppointment(req))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("rolled back");

        verify(veterinarianRepository).saveAndFlush(vet);
        verify(appointmentRepository, never()).saveAndFlush(any());
    }

    @Test
    void assignsServerOwnedFeeAndScheduledStatusOnSuccessfulBooking() {
        Veterinarian vet = new Veterinarian("Dr. Marco Villanueva", "VET-102", "Surgery", 2, new BigDecimal("900.00"));
        vet.setId(2L);
        Owner owner = new Owner("Maria Santos", "0917-555-0101", "maria@example.com");
        Pet pet = new Pet("MC-UNIT-3", "Bantay", "Dog", "Aspin");
        pet.setId(1L);
        pet.setOwner(owner);
        LocalDateTime slot = LocalDateTime.of(2026, 11, 26, 14, 0);

        when(veterinarianRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(vet));
        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(veterinarianRepository.saveAndFlush(vet)).thenReturn(vet);
        when(appointmentRepository.existsByVeterinarianIdAndAppointmentDate(2L, slot)).thenReturn(false);
        when(appointmentRepository.saveAndFlush(any(Appointment.class))).thenAnswer(inv -> {
            Appointment saved = inv.getArgument(0);
            saved.setId(42L);
            return saved;
        });

        BookAppointmentRequest req = new BookAppointmentRequest(1L, 2L, slot, "  Post-op suture check  ");
        AppointmentDTO dto = workflowService.bookAppointment(req);

        ArgumentCaptor<Appointment> captor = ArgumentCaptor.forClass(Appointment.class);
        verify(appointmentRepository).saveAndFlush(captor.capture());

        assertThat(dto.getId()).isEqualTo(42L);
        assertThat(dto.getStatus()).isEqualTo("SCHEDULED");
        assertThat(dto.getConsultationFee()).isEqualByComparingTo(new BigDecimal("900.00"));
        assertThat(dto.getRemainingSlotsAfterBooking()).isEqualTo(1);
        assertThat(captor.getValue().getReason()).isEqualTo("Post-op suture check");
        assertThat(vet.getRemainingSlots()).isEqualTo(1);
    }
}
