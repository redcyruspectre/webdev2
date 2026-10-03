package com.redcy.webdev2.controller;

import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.redcy.webdev2.model.Pet;
import com.redcy.webdev2.service.PetService;

@RestController
@RequestMapping("/api/pets")
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping
    public ResponseEntity<Pet> registerPet(@RequestBody Pet pet) {
        Pet saved = petService.registerPet(pet);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<Pet>> getAllPets() {
        return ResponseEntity.ok(petService.getAllPets());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pet> getPetById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(petService.getPetById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pet> updatePet(@PathVariable("id") Long id, @RequestBody Pet updated) {
        return ResponseEntity.ok(petService.updatePet(id, updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removePet(@PathVariable("id") Long id) {
        petService.removePet(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/species")
    public ResponseEntity<List<Pet>> getBySpecies(@RequestParam("name") String name) {
        return ResponseEntity.ok(petService.getPetsBySpecies(name));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Pet>> searchByName(@RequestParam("keyword") String keyword) {
        return ResponseEntity.ok(petService.searchPetsByName(keyword));
    }

    @GetMapping("/species-list")
    public ResponseEntity<List<String>> getSpeciesList() {
        return ResponseEntity.ok(petService.getAllSpecies());
    }

    @PostMapping("/batch")
    public ResponseEntity<List<Pet>> batchRegister(@RequestBody List<Pet> pets) {
        List<Pet> saved = petService.batchRegister(pets);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDuplicateMicrochip(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of(
                        "error", "Data integrity violation (transaction rolled back)",
                        "detail", ex.getMostSpecificCause().getMessage()
                ));
    }
}
