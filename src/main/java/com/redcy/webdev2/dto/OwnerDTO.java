package com.redcy.webdev2.dto;

public class OwnerDTO {

    private Long id;
    private String fullName;
    private String phone;
    private String email;
    private int petCount;

    public OwnerDTO() {
    }

    public OwnerDTO(Long id, String fullName, String phone, String email, int petCount) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.petCount = petCount;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getPetCount() {
        return petCount;
    }

    public void setPetCount(int petCount) {
        this.petCount = petCount;
    }
}
