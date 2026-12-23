package com.equipmenttracker.equipment.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;

/**
 * EQ-12: a details update must not overwrite a status change made concurrently
 * by another operation (e.g. a loan or a maintenance request).
 */
@SpringBootTest
class EquipmentUpdateConcurrencyIT {

    @Autowired
    private EquipmentService service;

    @Autowired
    private EquipmentRepository repository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private final String equipmentId = "EQ-" + UUID.randomUUID();

    @AfterEach
    void cleanUp() {
        repository.deleteById(equipmentId);
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    void updateDoesNotOverwriteConcurrentStatusChange() throws Exception {
        repository.saveAndFlush(
                new Equipment(equipmentId, "Arduino Uno Kit", "Electronics", "Laboratory 2"));

        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        CountDownLatch locked = new CountDownLatch(1);
        CountDownLatch releaseStatusChange = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            // Operation A (like a loan): locks the row, then changes the status.
            Future<?> statusChange = executor.submit(() -> transaction.executeWithoutResult(status -> {
                Equipment equipment = repository.findByIdForUpdate(equipmentId).orElseThrow();
                locked.countDown();
                await(releaseStatusChange);
                equipment.changeStatus(EquipmentStatus.LOANED);
            }));
            assertThat(locked.await(5, TimeUnit.SECONDS)).isTrue();

            // Operation B: a details update that starts while A holds the lock.
            Future<?> detailsUpdate = executor.submit(() -> service.update(equipmentId,
                    new UpdateEquipmentRequest(
                            "Arduino Mega Kit", "Computing", "Laboratory 3", null, null)));
            Thread.sleep(500); // give B time to reach the locked row
            releaseStatusChange.countDown();

            statusChange.get(10, TimeUnit.SECONDS);
            detailsUpdate.get(10, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }

        Equipment result = repository.findById(equipmentId).orElseThrow();
        assertThat(result.getName()).isEqualTo("Arduino Mega Kit");
        assertThat(result.getStatus()).isEqualTo(EquipmentStatus.LOANED);
    }
}