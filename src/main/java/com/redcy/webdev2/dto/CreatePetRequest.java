package com.redcy.webdev2.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreatePetRequest {

    @NotBlank(message = "Microchip number is required.")
    @Size(min = 3, max = 50, message = "Microchip number must be between 3 and 50 characters.")
    private String microchipNumber;

    @NotBlank(message = "Pet name is required.")
    @Size(min = 2, max = 100, message = "Pet name must be between 2 and 100 characters.")
    private String name;

    @NotBlank(message = "Pet species is required.")
    @Size(max = 50, message = "Pet species must not exceed 50 characters.")
    private String species;

    @Size(max = 100, message = "Pet breed must not exceed 100 characters.")
    private String breed;

    @Min(value = 0, message = "Age must be 0 or greater.")
    private Integer age;

    @Email(message = "Owner email must be a valid email address.")
    private String ownerEmail;

    private Long ownerId;

    public CreatePetRequest() {
    }

    public CreatePetRequest(String microchipNumber, String name, String species, String breed) {
        this.microchipNumber = microchipNumber;
        this.name = name;
        this.species = species;
        this.breed = breed;
    }

    public CreatePetRequest(String microchipNumber, String name, String species, String breed, Integer age, String ownerEmail) {
        this.microchipNumber = microchipNumber;
        this.name = name;
        this.species = species;
        this.breed = breed;
        this.age = age;
        this.ownerEmail = ownerEmail;
    }

    public String getMicrochipNumber() {
        return microchipNumber;
    }

    public void setMicrochipNumber(String microchipNumber) {
        this.microchipNumber = microchipNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public void setOwnerEmail(String ownerEmail) {
        this.ownerEmail = ownerEmail;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
