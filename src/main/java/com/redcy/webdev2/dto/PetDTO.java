package com.redcy.webdev2.dto;

public class PetDTO {

    private Long id;
    private String microchipNumber;
    private String name;
    private String species;
    private String breed;
    private Integer age;
    private String ownerEmail;

    public PetDTO() {
    }

    public PetDTO(Long id, String microchipNumber, String name, String species, String breed) {
        this(id, microchipNumber, name, species, breed, null, null);
    }

    public PetDTO(Long id, String microchipNumber, String name, String species, String breed, Integer age, String ownerEmail) {
        this.id = id;
        this.microchipNumber = microchipNumber;
        this.name = name;
        this.species = species;
        this.breed = breed;
        this.age = age;
        this.ownerEmail = ownerEmail;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
}
