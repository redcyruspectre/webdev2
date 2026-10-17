package com.redcy.webdev2.dto;

import jakarta.validation.constraints.NotBlank;

public class CreatePetRequest {

    @NotBlank(message = "Microchip number is required.")
    private String microchipNumber;

    @NotBlank(message = "Pet name is required.")
    private String name;

    @NotBlank(message = "Pet species is required.")
    private String species;

    private String breed;

    public CreatePetRequest() {
    }

    public CreatePetRequest(String microchipNumber, String name, String species, String breed) {
        this.microchipNumber = microchipNumber;
        this.name = name;
        this.species = species;
        this.breed = breed;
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
}
