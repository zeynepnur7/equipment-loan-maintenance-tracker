package com.equipmenttracker.equipment.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import java.util.UUID;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.service.CreateEquipmentRequest;
import com.equipmenttracker.equipment.service.EquipmentDeletionService;
import com.equipmenttracker.equipment.service.EquipmentRetirementService;
import com.equipmenttracker.equipment.service.EquipmentService;
import com.equipmenttracker.equipment.service.UpdateEquipmentRequest;
import com.equipmenttracker.equipment.service.EquipmentDeletionNotAllowedException;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.InvalidStatusTransitionException;
import com.equipmenttracker.loan.LoanException;
import com.equipmenttracker.security.DemoUserConfig;
import com.equipmenttracker.security.SecurityConfig;
import com.equipmenttracker.equipment.service.DuplicateEquipmentException;
import com.equipmenttracker.equipment.service.InvalidEquipmentException;
import com.equipmenttracker.equipment.service.EquipmentNotFoundException;

/**
 * KAN-73: equipment REST API and authorization matrix (SR-EQ-01, SR-EQ-21).
 */
@WebMvcTest(EquipmentController.class)
@Import({SecurityConfig.class, DemoUserConfig.class})
class EquipmentControllerTest {

    private static final String BORROWER_PASSWORD = UUID.randomUUID().toString();
    private static final String MANAGER_PASSWORD = UUID.randomUUID().toString();
    private static final String TECHNICIAN_PASSWORD = UUID.randomUUID().toString();

    @DynamicPropertySource
    static void configurePasswords(DynamicPropertyRegistry registry) {
        registry.add("TRACKER_BORROWER_PASSWORD", () -> BORROWER_PASSWORD);
        registry.add("TRACKER_MANAGER_PASSWORD", () -> MANAGER_PASSWORD);
        registry.add("TRACKER_TECHNICIAN_PASSWORD", () -> TECHNICIAN_PASSWORD);
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EquipmentService equipmentService;

    @MockitoBean
    private EquipmentRetirementService retirementService;

    @MockitoBean
    private EquipmentDeletionService deletionService;

    private static final String CREATE_BODY = """
            {"equipmentId":"EQ-001","name":"Arduino Uno Kit","category":"Electronics",
             "location":"Laboratory 2","description":"Starter kit","serialNumber":"SN-1"}
            """;

    @Test
    void managerCreatesEquipmentAndGets201() { // SR-EQ-01
        when(equipmentService.create(any(CreateEquipmentRequest.class)))
                .thenReturn(new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2"));

        try {
            mockMvc.perform(post("/api/equipment")
                            .with(csrf())
                            .with(httpBasic("MANAGER-1", MANAGER_PASSWORD))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(CREATE_BODY))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.equipmentId").value("EQ-001"))
                    .andExpect(jsonPath("$.name").value("Arduino Uno Kit"));
        } catch (Exception e) {
            throw new AssertionError(e);
        }

        verify(equipmentService).create(any(CreateEquipmentRequest.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"BORROWER-1", "TECHNICIAN-1"})
    void borrowersAndTechniciansCannotCreateEquipment(String username) throws Exception { // SR-EQ-21
        String password = "BORROWER-1".equals(username) ? BORROWER_PASSWORD : TECHNICIAN_PASSWORD;

        mockMvc.perform(post("/api/equipment")
                        .with(csrf())
                        .with(httpBasic(username, password))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CREATE_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        verifyNoInteractions(equipmentService);
    }

    private ResultActions createAsManager() throws Exception {
        return mockMvc.perform(post("/api/equipment")
                .with(csrf())
                .with(httpBasic("MANAGER-1", MANAGER_PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content(CREATE_BODY));
    }

    @Test
    void createWithInvalidInputReturns400() throws Exception { // SR-EQ-06, SR-EQ-22
        when(equipmentService.create(any(CreateEquipmentRequest.class)))
                .thenThrow(new InvalidEquipmentException("Name is required"));

        createAsManager()
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_EQUIPMENT"))
                .andExpect(jsonPath("$.message").value("Name is required"));
    }

    @Test
    void createWithDuplicateEquipmentReturns409() throws Exception { // SR-EQ-05
        when(equipmentService.create(any(CreateEquipmentRequest.class)))
                .thenThrow(new DuplicateEquipmentException("Equipment ID already exists: EQ-001"));

        createAsManager()
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_EQUIPMENT"));
    }

    @Test
    void anyAuthenticatedUserCanGetEquipmentById() throws Exception { // SR-EQ-07, SR-EQ-08
        when(equipmentService.getById("EQ-001"))
                .thenReturn(new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2"));

        mockMvc.perform(get("/api/equipment/EQ-001")
                        .with(httpBasic("BORROWER-1", BORROWER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.equipmentId").value("EQ-001"))
                .andExpect(jsonPath("$.location").value("Laboratory 2"));
    }

    @Test
    void getUnknownEquipmentReturns404() throws Exception {
        when(equipmentService.getById("EQ-404"))
                .thenThrow(new EquipmentNotFoundException("Equipment not found: EQ-404"));

        mockMvc.perform(get("/api/equipment/EQ-404")
                        .with(httpBasic("TECHNICIAN-1", TECHNICIAN_PASSWORD)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("EQUIPMENT_NOT_FOUND"));
    }

    @Test
    void getEquipmentWithoutCredentialsReturns401() throws Exception {
        mockMvc.perform(get("/api/equipment/EQ-001"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(equipmentService);
    }

    @Test
    void listWithoutParametersReturnsAllEquipment() throws Exception { // SR-EQ-07
        when(equipmentService.filter(null, null)).thenReturn(List.of(
                new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2"),
                new Equipment("EQ-002", "Oscilloscope", "Electronics", "Laboratory 1")));

        mockMvc.perform(get("/api/equipment")
                        .with(httpBasic("BORROWER-1", BORROWER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].equipmentId").value("EQ-001"));
    }

    @Test
    void listFiltersByStatusAndCategory() throws Exception { // SR-EQ-10, SR-EQ-11
        mockMvc.perform(get("/api/equipment")
                        .param("status", "AVAILABLE")
                        .param("category", "Electronics")
                        .with(httpBasic("BORROWER-1", BORROWER_PASSWORD)))
                .andExpect(status().isOk());

        verify(equipmentService).filter(EquipmentStatus.AVAILABLE, "Electronics");
    }

    @Test
    void listSearchesByQuery() throws Exception { // SR-EQ-09
        mockMvc.perform(get("/api/equipment")
                        .param("query", "arduino")
                        .with(httpBasic("TECHNICIAN-1", TECHNICIAN_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(equipmentService).search("arduino");
    }

    @Test
    void listWithUnknownStatusReturns400() throws Exception { // SR-EQ-23
        mockMvc.perform(get("/api/equipment")
                        .param("status", "BROKEN")
                        .with(httpBasic("BORROWER-1", BORROWER_PASSWORD)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(equipmentService);
    }

    private static final String UPDATE_BODY = """
            {"name":"Arduino Uno Kit v2","category":"Electronics",
             "location":"Laboratory 3","description":"Updated","serialNumber":"SN-1"}
            """;

    private ResultActions updateAsManager() throws Exception {
        return mockMvc.perform(put("/api/equipment/EQ-001")
                .with(csrf())
                .with(httpBasic("MANAGER-1", MANAGER_PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content(UPDATE_BODY));
    }

    @Test
    void managerUpdatesEquipment() throws Exception { // SR-EQ-13
        when(equipmentService.update(eq("EQ-001"), any(UpdateEquipmentRequest.class)))
                .thenReturn(new Equipment("EQ-001", "Arduino Uno Kit v2", "Electronics", "Laboratory 3"));

        updateAsManager()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Arduino Uno Kit v2"))
                .andExpect(jsonPath("$.location").value("Laboratory 3"));

        verify(equipmentService).update(eq("EQ-001"), any(UpdateEquipmentRequest.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"BORROWER-1", "TECHNICIAN-1"})
    void borrowersAndTechniciansCannotUpdateEquipment(String username) throws Exception { // SR-EQ-21
        String password = "BORROWER-1".equals(username) ? BORROWER_PASSWORD : TECHNICIAN_PASSWORD;

        mockMvc.perform(put("/api/equipment/EQ-001")
                        .with(csrf())
                        .with(httpBasic(username, password))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPDATE_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        verifyNoInteractions(equipmentService);
    }

    @Test
    void updateUnknownEquipmentReturns404() throws Exception {
        when(equipmentService.update(eq("EQ-001"), any(UpdateEquipmentRequest.class)))
                .thenThrow(new EquipmentNotFoundException("Equipment not found: EQ-001"));

        updateAsManager()
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("EQUIPMENT_NOT_FOUND"));
    }

    @Test
    void updateWithInvalidInputReturns400() throws Exception { // SR-EQ-15
        when(equipmentService.update(eq("EQ-001"), any(UpdateEquipmentRequest.class)))
                .thenThrow(new InvalidEquipmentException("Name is required"));

        updateAsManager()
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_EQUIPMENT"));
    }

    private ResultActions retireAsManager() throws Exception {
        return mockMvc.perform(post("/api/equipment/EQ-001/retire")
                .with(csrf())
                .with(httpBasic("MANAGER-1", MANAGER_PASSWORD)));
    }

    @Test
    void managerRetiresEquipment() throws Exception { // SR-EQ-17
        Equipment retired = new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2");
        ReflectionTestUtils.setField(retired, "status", EquipmentStatus.RETIRED);
        when(retirementService.retire("EQ-001", "LAB_MANAGER")).thenReturn(retired);

        retireAsManager()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.equipmentId").value("EQ-001"))
                .andExpect(jsonPath("$.status").value("RETIRED"));

        verify(retirementService).retire("EQ-001", "LAB_MANAGER");
    }

    @ParameterizedTest
    @ValueSource(strings = {"BORROWER-1", "TECHNICIAN-1"})
    void borrowersAndTechniciansCannotRetireEquipment(String username) throws Exception { // SR-EQ-21
        String password = "BORROWER-1".equals(username) ? BORROWER_PASSWORD : TECHNICIAN_PASSWORD;

        mockMvc.perform(post("/api/equipment/EQ-001/retire")
                        .with(csrf())
                        .with(httpBasic(username, password)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        verifyNoInteractions(retirementService);
    }

    @Test
    void retireFromInvalidStatusReturns409() throws Exception { // SR-EQ-18
        when(retirementService.retire("EQ-001", "LAB_MANAGER"))
                .thenThrow(new InvalidStatusTransitionException(
                        EquipmentStatus.LOANED, EquipmentStatus.RETIRED));

        retireAsManager()
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_EQUIPMENT_TRANSITION"));
    }

    @Test
    void retireWithActiveLoanReturns409() throws Exception { // SR-EQ-18, AC-EQ-14
        when(retirementService.retire("EQ-001", "LAB_MANAGER"))
                .thenThrow(new LoanException(HttpStatus.CONFLICT, "EQUIPMENT_HAS_ACTIVE_LOAN",
                        "Equipment with an active loan cannot be retired."));

        retireAsManager()
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EQUIPMENT_HAS_ACTIVE_LOAN"));
    }

    @Test
    void managerDeletesEquipmentAndGets204() throws Exception { // BR-EQ-03
        mockMvc.perform(delete("/api/equipment/EQ-001")
                        .with(csrf())
                        .with(httpBasic("MANAGER-1", MANAGER_PASSWORD)))
                .andExpect(status().isNoContent());

        verify(deletionService).delete("EQ-001", "LAB_MANAGER");
    }

    @ParameterizedTest
    @ValueSource(strings = {"BORROWER-1", "TECHNICIAN-1"})
    void borrowersAndTechniciansCannotDeleteEquipment(String username) throws Exception { // SR-EQ-21
        String password = "BORROWER-1".equals(username) ? BORROWER_PASSWORD : TECHNICIAN_PASSWORD;

        mockMvc.perform(delete("/api/equipment/EQ-001")
                        .with(csrf())
                        .with(httpBasic(username, password)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        verifyNoInteractions(deletionService);
    }

    @Test
    void deleteNotAllowedReturns409() throws Exception { // SR-EQ-25, SR-EQ-28
        doThrow(new EquipmentDeletionNotAllowedException(
                "Retired equipment cannot be permanently deleted: EQ-001"))
                .when(deletionService).delete("EQ-001", "LAB_MANAGER");

        mockMvc.perform(delete("/api/equipment/EQ-001")
                        .with(csrf())
                        .with(httpBasic("MANAGER-1", MANAGER_PASSWORD)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DELETION_NOT_ALLOWED"));
    }

    private static Equipment equipment(String id, String category, EquipmentStatus status) {
        Equipment equipment = new Equipment(id, "Arduino " + id, category, "Laboratory 2");
        ReflectionTestUtils.setField(equipment, "status", status);
        return equipment;
    }

    @Test
    void searchResultsAreNarrowedByStatusAndCategory() throws Exception { // SR-EQ-09, 10, 11
        when(equipmentService.search("arduino")).thenReturn(List.of(
                equipment("EQ-001", "Electronics", EquipmentStatus.AVAILABLE),
                equipment("EQ-002", "Electronics", EquipmentStatus.LOANED),
                equipment("EQ-003", "Furniture", EquipmentStatus.AVAILABLE)));

        mockMvc.perform(get("/api/equipment")
                        .param("query", "arduino")
                        .param("status", "AVAILABLE")
                        .param("category", "electronics")
                        .with(httpBasic("BORROWER-1", BORROWER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].equipmentId").value("EQ-001"));
    }
}