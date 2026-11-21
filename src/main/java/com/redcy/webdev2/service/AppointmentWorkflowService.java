package com.redcy.webdev2.service;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redcy.webdev2.dto.AppointmentDTO;
import com.redcy.webdev2.dto.BookAppointmentRequest;
import com.redcy.webdev2.dto.VeterinarianDTO;
import com.redcy.webdev2.exception.ConflictException;
import com.redcy.webdev2.exception.ResourceNotFoundException;
import com.redcy.webdev2.model.Appointment;
import com.redcy.webdev2.model.Pet;
import com.redcy.webdev2.model.Veterinarian;
import com.redcy.webdev2.repository.AppointmentRepository;
import com.redcy.webdev2.repository.PetRepository;
import com.redcy.webdev2.repository.VeterinarianRepository;

@Service
public class AppointmentWorkflowService {

    private final VeterinarianRepository veterinarianRepository;
    private final PetRepository petRepository;
    private final AppointmentRepository appointmentRepository;

    public AppointmentWorkflowService(VeterinarianRepository veterinarianRepository,
                                      PetRepository petRepository,
                                      AppointmentRepository appointmentRepository) {
        this.veterinarianRepository = veterinarianRepository;
        this.petRepository = petRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional(readOnly = true)
    public List<VeterinarianDTO> listVeterinarians() {
        return veterinarianRepository.findAll().stream()
                .map(this::toVetDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentDTO> listAppointments() {
        return appointmentRepository.findAllWithDetails().stream()
                .map(this::toAppointmentDTO)
                .toList();
    }

    /**
     * Atomic business workflow:
     * 1. Acquire a pessimistic write lock on the selected Veterinarian row.
     * 2. Verify Pet existence and remaining daily slot capacity.
     * 3. Write #1: decrement veterinarian.remainingSlots and flush to the database.
     * 4. Write #2: validate unique (veterinarian, appointmentDate) slot and persist Appointment
     *    with server-owned status ("SCHEDULED") and consultationFee.
     * If Write #2 fails (e.g., duplicate slot conflict), the unchecked exception triggers a full
     * transaction rollback so Write #1 (slot decrement) is reverted atomically.
     */
    @Transactional
    @PreAuthorize("hasRole('CLINIC_MANAGER')")
    public AppointmentDTO bookAppointment(BookAppointmentRequest request) {
        Veterinarian vet = veterinarianRepository.findByIdForUpdate(request.getVeterinarianId())
                .orElseThrow(() -> new ResourceNotFoundException("Veterinarian", request.getVeterinarianId()));

        Pet pet = petRepository.findById(request.getPetId())
                .orElseThrow(() -> new ResourceNotFoundException("Pet", request.getPetId()));

        if (vet.getRemainingSlots() == null || vet.getRemainingSlots() <= 0) {
            throw new ConflictException(
                    vet.getFullName() + " has no remaining appointment slots available.");
        }

        // Write #1: decrement remaining capacity and flush inside the open transaction
        vet.setRemainingSlots(vet.getRemainingSlots() - 1);
        veterinarianRepository.saveAndFlush(vet);

        // Controlled post-write business/DB invariant check: duplicate slot rolls back Write #1
        if (appointmentRepository.existsByVeterinarianIdAndAppointmentDate(
                vet.getId(), request.getAppointmentDate())) {
            throw new ConflictException(
                    vet.getFullName() + " is already booked at " + request.getAppointmentDate()
                            + ". Capacity decrement was rolled back.");
        }

        // Write #2: insert Appointment with server-owned status and consultation fee
        Appointment appointment = new Appointment(
                request.getAppointmentDate(),
                request.getReason().trim(),
                "SCHEDULED",
                pet,
                vet,
                vet.getConsultationFee()
        );
        Appointment saved = appointmentRepository.saveAndFlush(appointment);
        return toAppointmentDTO(saved);
    }

    private VeterinarianDTO toVetDTO(Veterinarian vet) {
        return new VeterinarianDTO(
                vet.getId(),
                vet.getFullName(),
                vet.getLicenseNumber(),
                vet.getSpecialization(),
                vet.getRemainingSlots(),
                vet.getConsultationFee()
        );
    }

    private AppointmentDTO toAppointmentDTO(Appointment appt) {
        Pet pet = appt.getPet();
        String ownerName = (pet != null && pet.getOwner() != null) ? pet.getOwner().getFullName() : "Unassigned";
        Veterinarian vet = appt.getVeterinarian();
        return new AppointmentDTO(
                appt.getId(),
                appt.getAppointmentDate(),
                appt.getReason(),
                appt.getStatus(),
                appt.getConsultationFee(),
                pet != null ? pet.getId() : null,
                pet != null ? pet.getName() : null,
                ownerName,
                vet != null ? vet.getId() : null,
                vet != null ? vet.getFullName() : null,
                vet != null ? vet.getRemainingSlots() : null
        );
    }
}
