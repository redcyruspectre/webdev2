package com.redcy.webdev2.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.redcy.webdev2.dto.CreateOwnerRequest;
import com.redcy.webdev2.dto.OwnerDTO;
import com.redcy.webdev2.dto.UpdateOwnerRequest;
import com.redcy.webdev2.service.OwnerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/owners")
public class OwnerController {

    private final OwnerService ownerService;

    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @GetMapping
    public ResponseEntity<List<OwnerDTO>> getAll() {
        return ResponseEntity.ok(ownerService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OwnerDTO> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(ownerService.findById(id));
    }

    @PostMapping
    public ResponseEntity<OwnerDTO> create(@Valid @RequestBody CreateOwnerRequest request) {
        OwnerDTO created = ownerService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OwnerDTO> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody CreateOwnerRequest request) {
        return ResponseEntity.ok(ownerService.update(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<OwnerDTO> patch(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateOwnerRequest request) {
        return ResponseEntity.ok(ownerService.patch(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        ownerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
