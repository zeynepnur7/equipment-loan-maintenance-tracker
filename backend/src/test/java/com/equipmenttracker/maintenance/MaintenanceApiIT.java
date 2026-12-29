package com.equipmenttracker.maintenance;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MaintenanceApiIT {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private MaintenanceService service;

    @Autowired
    private MaintenanceRepository repository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    private String equipmentId;

    @BeforeEach
    void setUp() {
        equipmentId = UUID.randomUUID().toString();

        equipmentRepository.saveAndFlush(new Equipment(
                equipmentId, "Test Equipment",
                "Laboratory", "Lab-1"));
    }

    @AfterEach
    void cleanUp() {
        repository.deleteAll(
                repository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId));

        equipmentRepository.deleteById(equipmentId);
    }

    private String createRecord() {
        return service.createManualMaintenance(
                equipmentId, "Inspection required",
                "TECHNICIAN").getMaintenanceId();
    }

    private String requestBody() {
        return """
                {"equipmentId":"%s","description":"Inspection required"}
                """.formatted(equipmentId);
    }

    @Test
    void shouldAllowTechnicianToCreateMaintenance() throws Exception {
        mvc.perform(post("/api/maintenance")
                .with(user("TECHNICIAN-1").roles("TECHNICIAN"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.origin").value("MANUAL"))
                .andExpect(jsonPath("$.equipmentId").value(equipmentId));

        assertEquals(EquipmentStatus.MAINTENANCE,
                equipmentRepository.findById(equipmentId)
                        .orElseThrow().getStatus());
    }

    @Test
    void shouldAllowTechnicianToPerformFullLifecycle() throws Exception {
        String id = createRecord();

        mvc.perform(post("/api/maintenance/{id}/start", id)
                .with(user("TECHNICIAN-1").roles("TECHNICIAN"))
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.technicianId").value("TECHNICIAN-1"));

        mvc.perform(put("/api/maintenance/{id}", id)
                .with(user("TECHNICIAN-1").roles("TECHNICIAN"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"description":"Repaired","notes":"Component replaced"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Repaired"));

        mvc.perform(post("/api/maintenance/{id}/complete", id)
                .with(user("TECHNICIAN-1").roles("TECHNICIAN"))
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.completionDate").exists());

        assertEquals(EquipmentStatus.AVAILABLE,
                equipmentRepository.findById(equipmentId)
                        .orElseThrow().getStatus());
    }

    @Test
    void shouldAllowManagerToViewRecords() throws Exception {
        createRecord();

        mvc.perform(get("/api/maintenance")
                .param("equipmentId", equipmentId)
                .with(user("MANAGER-1").roles("LAB_MANAGER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("OPEN"));
    }

    @Test
    void shouldAllowTechnicianToViewRecords() throws Exception {
        createRecord();

        mvc.perform(get("/api/maintenance")
                .param("equipmentId", equipmentId)
                .with(user("TECHNICIAN-1").roles("TECHNICIAN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldRejectBorrowerAccess() throws Exception {
        mvc.perform(get("/api/maintenance")
                .with(user("BORROWER-1").roles("BORROWER")))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/maintenance")
                .with(user("BORROWER-1").roles("BORROWER"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody()))
                .andExpect(status().isForbidden());

        assertTrue(repository
                .findByEquipmentIdOrderByCreatedAtDesc(equipmentId)
                .isEmpty());
    }

    @Test
    void shouldRejectManagerWriteOperations() throws Exception {
        mvc.perform(post("/api/maintenance")
                .with(user("MANAGER-1").roles("LAB_MANAGER"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody()))
                .andExpect(status().isForbidden());

        String id = createRecord();

        mvc.perform(post("/api/maintenance/{id}/start", id)
                .with(user("MANAGER-1").roles("LAB_MANAGER"))
                .with(csrf()))
                .andExpect(status().isForbidden());

        mvc.perform(put("/api/maintenance/{id}", id)
                .with(user("MANAGER-1").roles("LAB_MANAGER"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"description":"Changed","notes":"Changed"}
                        """))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/maintenance/{id}/complete", id)
                .with(user("MANAGER-1").roles("LAB_MANAGER"))
                .with(csrf()))
                .andExpect(status().isForbidden());

        assertEquals(MaintenanceStatus.OPEN,
                repository.findById(id).orElseThrow().getStatus());

        assertEquals("Inspection required",
                repository.findById(id).orElseThrow().getDescription());
    }

    @Test
    void shouldRejectUnauthenticatedAccess() throws Exception {
        mvc.perform(get("/api/maintenance"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectInvalidTransition() throws Exception {
        String id = createRecord();

        mvc.perform(post("/api/maintenance/{id}/complete", id)
                .with(user("TECHNICIAN-1").roles("TECHNICIAN"))
                .with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code")
                        .value("INVALID_MAINTENANCE_TRANSITION"));
    }

    @Test
    void shouldRejectBlankDescription() throws Exception {
        mvc.perform(post("/api/maintenance")
                .with(user("TECHNICIAN-1").roles("TECHNICIAN"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"equipmentId":"%s","description":""}
                        """.formatted(equipmentId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectMissingRecord() throws Exception {
        mvc.perform(post("/api/maintenance/{id}/start", "missing")
                .with(user("TECHNICIAN-1").roles("TECHNICIAN"))
                .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectOversizedDescription() throws Exception {
        mvc.perform(post("/api/maintenance")
                .with(user("TECHNICIAN-1").roles("TECHNICIAN"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"equipmentId":"%s","description":"%s"}
                        """.formatted(equipmentId, "A".repeat(1001))))
                .andExpect(status().isBadRequest());

        assertTrue(repository
                .findByEquipmentIdOrderByCreatedAtDesc(equipmentId)
                .isEmpty());

        assertEquals(EquipmentStatus.AVAILABLE,
                equipmentRepository.findById(equipmentId)
                        .orElseThrow().getStatus());
    }

    @Test
    void shouldRejectOversizedNotesWithoutChangingRecord() throws Exception {
        String id = createRecord();
        service.startMaintenance(id, "TECHNICIAN-1", "TECHNICIAN");

        mvc.perform(put("/api/maintenance/{id}", id)
                .with(user("TECHNICIAN-1").roles("TECHNICIAN"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"description":"Changed","notes":"%s"}
                        """.formatted("A".repeat(1001))))
                .andExpect(status().isBadRequest());

        MaintenanceRecord persisted = repository.findById(id).orElseThrow();

        assertEquals("Inspection required", persisted.getDescription());
        assertNull(persisted.getNotes());
        assertEquals(MaintenanceStatus.IN_PROGRESS, persisted.getStatus());
    }

}
