package com.equipmenttracker.equipment.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import com.equipmenttracker.equipment.service.EquipmentDeletionService;
import com.equipmenttracker.equipment.service.EquipmentRetirementService;
import com.equipmenttracker.equipment.service.EquipmentService;
import com.equipmenttracker.security.DemoUserConfig;
import com.equipmenttracker.security.SecurityConfig;

/**
 * KAN-79: the real EquipmentService validation reaches the client as
 * 400 INVALID_EQUIPMENT (SR-EQ-06, SR-EQ-15, SR-EQ-22). Only the repository is mocked.
 */
@WebMvcTest(EquipmentController.class)
@Import({SecurityConfig.class, DemoUserConfig.class, EquipmentService.class})
class EquipmentApiValidationTest {

    private static final String MANAGER_PASSWORD = UUID.randomUUID().toString();

    @DynamicPropertySource
    static void configurePasswords(DynamicPropertyRegistry registry) {
        registry.add("TRACKER_BORROWER_PASSWORD", () -> UUID.randomUUID().toString());
        registry.add("TRACKER_MANAGER_PASSWORD", () -> MANAGER_PASSWORD);
        registry.add("TRACKER_TECHNICIAN_PASSWORD", () -> UUID.randomUUID().toString());
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EquipmentRepository equipmentRepository;

    @MockitoBean
    private EquipmentRetirementService retirementService;

    @MockitoBean
    private EquipmentDeletionService deletionService;

    private static String body(String field, String value) {
        return """
                {"equipmentId":"%s","name":"%s","category":"%s","location":"%s",
                 "description":"Starter kit","serialNumber":"%s"}
                """.formatted(
                field.equals("equipmentId") ? value : "EQ-001",
                field.equals("name") ? value : "Arduino Uno Kit",
                field.equals("category") ? value : "Electronics",
                field.equals("location") ? value : "Laboratory 2",
                field.equals("serialNumber") ? value : "SN-1");
    }

    @ParameterizedTest
    @CsvSource({
            "equipmentId,64",
            "name,255",
            "category,100",
            "location,255",
            "serialNumber,100"
    })
    void createWithTooLongValueReturns400(String field, int max) throws Exception {
        mockMvc.perform(post("/api/equipment")
                        .with(csrf())
                        .with(httpBasic("MANAGER-1", MANAGER_PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(field, "x".repeat(max + 1))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_EQUIPMENT"))
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.containsString(field)));

        verifyNoInteractions(equipmentRepository);
    }

    @ParameterizedTest
    @CsvSource({
            "name,255",
            "category,100",
            "location,255",
            "serialNumber,100"
    })
    void updateWithTooLongValueReturns400(String field, int max) throws Exception {
        when(equipmentRepository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(
                new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2")));

        mockMvc.perform(put("/api/equipment/EQ-001")
                        .with(csrf())
                        .with(httpBasic("MANAGER-1", MANAGER_PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(field, "x".repeat(max + 1))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_EQUIPMENT"));
    }
}