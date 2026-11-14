package com.redcy.webdev2.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AppointmentDTO {

    private Long id;
    private LocalDateTime appointmentDate;
    private String reason;
    private String status;
    private BigDecimal consultationFee;
    private Long petId;
    private String petName;
    private String ownerName;
    private Long veterinarianId;
    private String veterinarianName;
    private Integer remainingSlotsAfterBooking;

    public AppointmentDTO() {
    }

    public AppointmentDTO(Long id, LocalDateTime appointmentDate, String reason, String status,
                          BigDecimal consultationFee, Long petId, String petName, String ownerName,
                          Long veterinarianId, String veterinarianName, Integer remainingSlotsAfterBooking) {
        this.id = id;
        this.appointmentDate = appointmentDate;
        this.reason = reason;
        this.status = status;
        this.consultationFee = consultationFee;
        this.petId = petId;
        this.petName = petName;
        this.ownerName = ownerName;
        this.veterinarianId = veterinarianId;
        this.veterinarianName = veterinarianName;
        this.remainingSlotsAfterBooking = remainingSlotsAfterBooking;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(BigDecimal consultationFee) {
        this.consultationFee = consultationFee;
    }

    public Long getPetId() {
        return petId;
    }

    public void setPetId(Long petId) {
        this.petId = petId;
    }

    public String getPetName() {
        return petName;
    }

    public void setPetName(String petName) {
        this.petName = petName;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public Long getVeterinarianId() {
        return veterinarianId;
    }

    public void setVeterinarianId(Long veterinarianId) {
        this.veterinarianId = veterinarianId;
    }

    public String getVeterinarianName() {
        return veterinarianName;
    }

    public void setVeterinarianName(String veterinarianName) {
        this.veterinarianName = veterinarianName;
    }

    public Integer getRemainingSlotsAfterBooking() {
        return remainingSlotsAfterBooking;
    }

    public void setRemainingSlotsAfterBooking(Integer remainingSlotsAfterBooking) {
        this.remainingSlotsAfterBooking = remainingSlotsAfterBooking;
    }
}
