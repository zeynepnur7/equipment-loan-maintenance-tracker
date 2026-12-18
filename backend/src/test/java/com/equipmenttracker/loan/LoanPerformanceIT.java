
package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.equipmenttracker.equipment.EquipmentStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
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
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LoanPerformanceIT {

    private static final int EQUIPMENT_COUNT = 1000;
    private static final int EXISTING_LOANS = 200;
    private static final int CONCURRENT_USERS = 20;

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",
                () -> "jdbc:postgresql://localhost:5432/equipment_tracker_test");
        registry.add("spring.datasource.username", () -> "postgres");
        registry.add("spring.datasource.password", () -> "postgres");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private InMemoryEquipmentGateway equipmentGateway;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        resetTestData();

        LocalDate today = LocalDate.now();
        List<Loan> existingLoans = new ArrayList<>();

        for (int i = 0; i < EQUIPMENT_COUNT; i++) {
            String equipmentId = "EQ-PERF-" + i;

            if (i < EXISTING_LOANS) {
                equipmentGateway.register(
                        equipmentId, EquipmentStatus.LOANED);

                existingLoans.add(new Loan(
                        equipmentId,
                        "EXISTING-BORROWER-" + i,
                        today,
                        today.plusDays(7)));
            } else {
                equipmentGateway.register(
                        equipmentId, EquipmentStatus.AVAILABLE);
            }
        }

        loanRepository.saveAllAndFlush(existingLoans);

        assertThat(loanRepository.count())
                .isEqualTo(EXISTING_LOANS);
    }

    @AfterEach
    void cleanUp() {
        resetTestData();
    }

    private void resetTestData() {
        jdbcTemplate.execute("DELETE FROM maintenance_records");
        jdbcTemplate.execute("DELETE FROM loans");
        equipmentGateway.clear();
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
                            "EQ-PERF-" + (EXISTING_LOANS + userId);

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
                                    .with(user("PERF-BORROWER-" + userId)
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

        assertThat(loanRepository.count())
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
