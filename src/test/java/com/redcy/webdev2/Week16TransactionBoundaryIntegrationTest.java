package com.redcy.webdev2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import com.redcy.webdev2.dto.AppointmentDTO;
import com.redcy.webdev2.dto.BookAppointmentRequest;
import com.redcy.webdev2.exception.ConflictException;
import com.redcy.webdev2.model.Veterinarian;
import com.redcy.webdev2.repository.AppointmentRepository;
import com.redcy.webdev2.repository.VeterinarianRepository;
import com.redcy.webdev2.service.AppointmentWorkflowService;

/**
 * Week 16 (F4) Transaction Boundary Integration Tests.
 *
 * IMPORTANT: Test methods are intentionally NOT annotated with @Transactional!
 * Wrapping a rollback test in a test-level @Transactional can mask the production proxy
 * commit/rollback boundary and create false positives. Instead, each test calls the real
 * Spring-managed @Transactional service method and verifies database state before and after
 * using independent REQUIRES_NEW transactions.
 */
@SpringBootTest
@WithMockUser(username = "tx-manager", roles = "CLINIC_MANAGER")
class Week16TransactionBoundaryIntegrationTest {

    @Autowired
    private AppointmentWorkflowService workflowService;

    @Autowired
    private VeterinarianRepository veterinarianRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private <T> T readInIndependentTransaction(java.util.function.Supplier<T> reader) {
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        tx.setReadOnly(true);
        return tx.execute(status -> reader.get());
    }

    @Test
    void commitsVeterinarianSlotDecrementAndAppointmentAtomicallyAcrossServiceBoundary() {
        int slotsBefore = readInIndependentTransaction(
                () -> veterinarianRepository.findById(2L).orElseThrow().getRemainingSlots());
        long apptsBefore = readInIndependentTransaction(appointmentRepository::count);

        LocalDateTime slot = LocalDateTime.of(2026, 12, 1, 10, 0);
        AppointmentDTO booked = workflowService.bookAppointment(
                new BookAppointmentRequest(1L, 2L, slot, "F4 atomic commit boundary test"));

        try {
            int slotsAfter = readInIndependentTransaction(
                    () -> veterinarianRepository.findById(2L).orElseThrow().getRemainingSlots());
            long apptsAfter = readInIndependentTransaction(appointmentRepository::count);

            assertThat(booked.getStatus()).isEqualTo("SCHEDULED");
            assertThat(slotsAfter).isEqualTo(slotsBefore - 1);
            assertThat(apptsAfter).isEqualTo(apptsBefore + 1);
        } finally {
            // Restore state cleanly so other tests remain repeatable
            TransactionTemplate cleanup = new TransactionTemplate(transactionManager);
            cleanup.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
            cleanup.executeWithoutResult(status -> {
                appointmentRepository.deleteById(booked.getId());
                Veterinarian vet = veterinarianRepository.findById(2L).orElseThrow();
                vet.setRemainingSlots(slotsBefore);
                veterinarianRepository.save(vet);
            });
        }
    }

    @Test
    void rollsBackFirstWriteVeterinarianSlotDecrementWhenPostWriteDuplicateSlotFails() {
        // Seeded Appointment #1 already occupies Vet #1 at 2026-11-18T10:00:00
        LocalDateTime alreadyBookedSlot = LocalDateTime.of(2026, 11, 18, 10, 0);

        int slotsBefore = readInIndependentTransaction(
                () -> veterinarianRepository.findById(1L).orElseThrow().getRemainingSlots());
        long apptsBefore = readInIndependentTransaction(appointmentRepository::count);

        BookAppointmentRequest duplicateRequest = new BookAppointmentRequest(
                2L, 1L, alreadyBookedSlot, "F4 post-write rollback verification");

        // Write #1 decrements remainingSlots and calls saveAndFlush(vet), then duplicate-slot
        // check throws ConflictException, triggering Spring @Transactional rollback of Write #1.
        assertThatThrownBy(() -> workflowService.bookAppointment(duplicateRequest))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("rolled back");

        int slotsAfter = readInIndependentTransaction(
                () -> veterinarianRepository.findById(1L).orElseThrow().getRemainingSlots());
        long apptsAfter = readInIndependentTransaction(appointmentRepository::count);

        assertThat(slotsAfter).isEqualTo(slotsBefore);
        assertThat(apptsAfter).isEqualTo(apptsBefore);
    }
}
