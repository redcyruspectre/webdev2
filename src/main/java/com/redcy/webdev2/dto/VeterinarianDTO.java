package com.redcy.webdev2.dto;

import java.math.BigDecimal;

public class VeterinarianDTO {

    private Long id;
    private String fullName;
    private String licenseNumber;
    private String specialization;
    private Integer remainingSlots;
    private BigDecimal consultationFee;

    public VeterinarianDTO() {
    }

    public VeterinarianDTO(Long id, String fullName, String licenseNumber, String specialization,
                           Integer remainingSlots, BigDecimal consultationFee) {
        this.id = id;
        this.fullName = fullName;
        this.licenseNumber = licenseNumber;
        this.specialization = specialization;
        this.remainingSlots = remainingSlots;
        this.consultationFee = consultationFee;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public Integer getRemainingSlots() {
        return remainingSlots;
    }

    public void setRemainingSlots(Integer remainingSlots) {
        this.remainingSlots = remainingSlots;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(BigDecimal consultationFee) {
        this.consultationFee = consultationFee;
    }
}
