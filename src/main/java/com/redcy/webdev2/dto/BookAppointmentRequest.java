package com.redcy.webdev2.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BookAppointmentRequest {

    @NotNull(message = "Pet selection is required.")
    private Long petId;

    @NotNull(message = "Veterinarian selection is required.")
    private Long veterinarianId;

    @NotNull(message = "Appointment date and time are required.")
    private LocalDateTime appointmentDate;

    @NotBlank(message = "Visit reason is required.")
    @Size(min = 3, max = 200, message = "Visit reason must be between 3 and 200 characters.")
    private String reason;

    public BookAppointmentRequest() {
    }

    public BookAppointmentRequest(Long petId, Long veterinarianId, LocalDateTime appointmentDate, String reason) {
        this.petId = petId;
        this.veterinarianId = veterinarianId;
        this.appointmentDate = appointmentDate;
        this.reason = reason;
    }

    public Long getPetId() {
        return petId;
    }

    public void setPetId(Long petId) {
        this.petId = petId;
    }

    public Long getVeterinarianId() {
        return veterinarianId;
    }

    public void setVeterinarianId(Long veterinarianId) {
        this.veterinarianId = veterinarianId;
    }

    public LocalDateTime getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDateTime appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
