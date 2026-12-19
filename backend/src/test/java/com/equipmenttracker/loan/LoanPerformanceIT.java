
package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LoanPerformanceIT {

    private static final int EQUIPMENT_COUNT = 1000;
    private static final int EXISTING_LOANS = 200;
    private static final int CONCURRENT_USERS = 20;

    private final String equipmentPrefix =
            "EQ-PERF-" + UUID.randomUUID() + "-";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        resetTestData();

        LocalDate today = LocalDate.now();
        List<Equipment> equipmentRecords = new ArrayList<>();
        List<Loan> existingLoans = new ArrayList<>();

        for (int i = 0; i < EQUIPMENT_COUNT; i++) {
            String equipmentId = equipmentPrefix + i;

            Equipment equipment = new Equipment(
                    equipmentId,
                    "Performance Test Equipment " + i,
                    "Electronics",
                    "Test Laboratory");

            if (i < EXISTING_LOANS) {
                existingLoans.add(new Loan(
                        equipmentId,
                        equipmentPrefix + "EX-" + i,
                        today,
                        today.plusDays(7)));
            }

            equipmentRecords.add(equipment);
        }

        equipmentRepository.saveAllAndFlush(equipmentRecords);

        List<Equipment> loanedEquipment =
                equipmentRepository.findAllById(
                        equipmentRecords.subList(0, EXISTING_LOANS)
                                .stream()
                                .map(Equipment::getEquipmentId)
                                .toList());

        assertThat(loanedEquipment).hasSize(EXISTING_LOANS);

        for (Equipment equipment : loanedEquipment) {
            equipment.changeStatus(EquipmentStatus.LOANED);
        }

        equipmentRepository.saveAllAndFlush(loanedEquipment);
        loanRepository.saveAllAndFlush(existingLoans);

        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM equipment WHERE equipment_id LIKE ?",
                Long.class, equipmentPrefix + "%"))
                .isEqualTo((long) EQUIPMENT_COUNT);

        assertThat(countTestLoans())
                .isEqualTo(EXISTING_LOANS);
    }

    @AfterEach
    void cleanUp() {
        resetTestData();
    }

    private long countTestLoans() {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM loans WHERE equipment_id LIKE ?",
                Long.class, equipmentPrefix + "%");
    }

    private void resetTestData() {
        String pattern = equipmentPrefix + "%";

        jdbcTemplate.update(
                "DELETE FROM waiting_requests WHERE equipment_id LIKE ?",
                pattern);

        jdbcTemplate.update(
                "DELETE FROM maintenance_records WHERE equipment_id LIKE ? "
                        + "OR loan_id IN (SELECT loan_id FROM loans "
                        + "WHERE equipment_id LIKE ?)",
                pattern, pattern);

        jdbcTemplate.update(
                "DELETE FROM loans WHERE equipment_id LIKE ?",
                pattern);

        jdbcTemplate.update(
                "DELETE FROM equipment WHERE equipment_id LIKE ?",
                pattern);
    }


    @RepeatedTest(3)
    void nfr01_measureLoanCreationResponseTime(
            RepetitionInfo repetitionInfo) throws Exception {

        ExecutorService executor =
                Executors.newFixedThreadPool(CONCURRENT_USERS);

        CountDownLatch readyLatch =
                new CountDownLatch(CONCURRENT_USERS);

        CountDownLatch startLatch = new CountDownLatch(1);

        List<Future<Double>> futures = new ArrayList<>();
        List<Double> responseTimes = new ArrayList<>();

        try {
            for (int i = 0; i < CONCURRENT_USERS; i++) {
                final int userId = i;

                futures.add(executor.submit(() -> {
                    String equipmentId =
                            equipmentPrefix + (EXISTING_LOANS + userId);

                    String requestBody = """
                            {
                              "equipmentId": "%s",
                              "dueDate": "%s"
                            }
                            """.formatted(
                                    equipmentId,
                                    LocalDate.now().plusDays(7));

                    readyLatch.countDown();
                    startLatch.await();

                    long startTime = System.nanoTime();

                    int status = mockMvc.perform(
                            post("/api/loans")
                                    .with(user(equipmentPrefix + "BORROWER-" + userId)
                                            .roles("BORROWER"))
                                    .with(csrf())
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(requestBody))
                            .andReturn()
                            .getResponse()
                            .getStatus();

                    double elapsedMs =
                            (System.nanoTime() - startTime)
                                    / 1_000_000.0;

                    assertThat(status).isEqualTo(201);

                    return elapsedMs;
                }));
            }

            assertThat(readyLatch.await(10, TimeUnit.SECONDS))
                    .isTrue();

            startLatch.countDown();

            for (Future<Double> future : futures) {
                responseTimes.add(future.get(60, TimeUnit.SECONDS));
            }

        } finally {
            executor.shutdownNow();

            assertThat(executor.awaitTermination(10, TimeUnit.SECONDS))
                    .isTrue();
        }

        Collections.sort(responseTimes);

        int p95Index =
                (int) Math.ceil(responseTimes.size() * 0.95) - 1;

        double p95 = responseTimes.get(p95Index);

        double average = responseTimes.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElseThrow();

        double maximum =
                responseTimes.get(responseTimes.size() - 1);

        assertThat(responseTimes).hasSize(CONCURRENT_USERS);

        assertThat(countTestLoans())
                .isEqualTo(EXISTING_LOANS + CONCURRENT_USERS);

        System.out.printf(
                Locale.ROOT,
                "NFR-01 RUN %d | Requests=%d | Average=%.2f ms "
                        + "| P95=%.2f ms | Max=%.2f ms%n",
                repetitionInfo.getCurrentRepetition(),
                responseTimes.size(),
                average,
                p95,
                maximum);
    }
}
