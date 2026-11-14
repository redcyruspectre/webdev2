package com.redcy.webdev2.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.redcy.webdev2.dto.AppointmentDTO;
import com.redcy.webdev2.dto.BookAppointmentRequest;
import com.redcy.webdev2.dto.VeterinarianDTO;
import com.redcy.webdev2.service.AppointmentWorkflowService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class AppointmentController {

    private final AppointmentWorkflowService workflowService;

    public AppointmentController(AppointmentWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @GetMapping("/veterinarians")
    public ResponseEntity<List<VeterinarianDTO>> getVeterinarians() {
        return ResponseEntity.ok(workflowService.listVeterinarians());
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentDTO>> getAppointments() {
        return ResponseEntity.ok(workflowService.listAppointments());
    }

    @PostMapping("/appointments/book")
    public ResponseEntity<AppointmentDTO> bookAppointment(@Valid @RequestBody BookAppointmentRequest request) {
        AppointmentDTO created = workflowService.bookAppointment(request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/appointments/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
