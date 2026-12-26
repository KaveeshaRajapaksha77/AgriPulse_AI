package com.agripulse.farmasset.controller;

import com.agripulse.farmasset.entity.Equipment;
import com.agripulse.farmasset.entity.EquipmentStatus;
import com.agripulse.farmasset.entity.EquipmentType;
import com.agripulse.farmasset.entity.Farm;
import com.agripulse.farmasset.entity.FarmSizeUnit;
import com.agripulse.farmasset.exception.GlobalExceptionHandler;
import com.agripulse.farmasset.exception.ResourceNotFoundException;
import com.agripulse.farmasset.service.EquipmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = {
                EquipmentControllerTest.TestConfig.class,
                EquipmentController.class,
                GlobalExceptionHandler.class
        },
        properties = {
                "spring.autoconfigure.exclude="
                        + "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,"
                        + "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration,"
                        + "org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration"
        }
)
class EquipmentControllerTest {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private EquipmentService equipmentService;

    private MockMvc mockMvc;
    private Farm sampleFarm;
    private Equipment sampleEquipment;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        sampleFarm = new Farm(
                "Green Valley Farm",
                "Kandy",
                new BigDecimal("25.50"),
                FarmSizeUnit.ACRES,
                "Irrigated vegetable farm"
        );
        sampleFarm.setId(1L);

        sampleEquipment = new Equipment(
                "EQ-PUMP-001",
                "North Field Irrigation Pump",
                EquipmentType.IRRIGATION_PUMP,
                "Grundfos",
                "CR 15-3",
                LocalDate.of(2025, 3, 15),
                EquipmentStatus.ACTIVE,
                sampleFarm
        );
        sampleEquipment.setId(10L);
        sampleEquipment.setCreatedAt(LocalDateTime.of(2026, 12, 18, 9, 0));
        sampleEquipment.setUpdatedAt(LocalDateTime.of(2026, 12, 18, 9, 0));
    }

    @Test
    void createEquipment_shouldReturn201Created() throws Exception {
        when(equipmentService.createEquipment(eq(1L), any(Equipment.class))).thenReturn(sampleEquipment);

        mockMvc.perform(post("/api/equipment/farms/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "equipmentCode": "EQ-PUMP-001",
                                  "name": "North Field Irrigation Pump",
                                  "type": "IRRIGATION_PUMP",
                                  "manufacturer": "Grundfos",
                                  "model": "CR 15-3",
                                  "installationDate": "2025-03-15",
                                  "status": "ACTIVE",
                                  "farm": {
                                    "id": 1,
                                    "name": "Green Valley Farm",
                                    "location": "Kandy",
                                    "size": 25.50,
                                    "sizeUnit": "ACRES"
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.equipmentCode").value("EQ-PUMP-001"))
                .andExpect(jsonPath("$.name").value("North Field Irrigation Pump"))
                .andExpect(jsonPath("$.type").value("IRRIGATION_PUMP"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(equipmentService).createEquipment(eq(1L), any(Equipment.class));
    }

    @Test
    void createEquipment_withInvalidData_shouldReturn400BadRequest() throws Exception {
        mockMvc.perform(post("/api/equipment/farms/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "equipmentCode": "",
                                  "name": "",
                                  "type": "IRRIGATION_PUMP",
                                  "status": "ACTIVE"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("equipmentCode")))
                .andExpect(jsonPath("$.message", containsString("name")));
    }

    @Test
    void getAllEquipment_shouldReturn200AndList() throws Exception {
        when(equipmentService.getAllEquipment()).thenReturn(List.of(sampleEquipment));

        mockMvc.perform(get("/api/equipment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].equipmentCode").value("EQ-PUMP-001"));

        verify(equipmentService).getAllEquipment();
    }

    @Test
    void getEquipmentById_whenExists_shouldReturn200() throws Exception {
        when(equipmentService.getEquipmentById(10L)).thenReturn(sampleEquipment);

        mockMvc.perform(get("/api/equipment/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("North Field Irrigation Pump"));

        verify(equipmentService).getEquipmentById(10L);
    }

    @Test
    void getEquipmentById_whenNotFound_shouldReturn404() throws Exception {
        when(equipmentService.getEquipmentById(99L))
                .thenThrow(new ResourceNotFoundException("Equipment not found with id: 99"));

        mockMvc.perform(get("/api/equipment/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Equipment not found with id: 99"));
    }

    @Test
    void getEquipmentByFarmId_shouldReturn200AndList() throws Exception {
        when(equipmentService.getEquipmentByFarmId(1L)).thenReturn(List.of(sampleEquipment));

        mockMvc.perform(get("/api/equipment/farms/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].equipmentCode").value("EQ-PUMP-001"));

        verify(equipmentService).getEquipmentByFarmId(1L);
    }

    @Test
    void getEquipmentByFarmId_whenFarmNotFound_shouldReturn404() throws Exception {
        when(equipmentService.getEquipmentByFarmId(99L))
                .thenThrow(new ResourceNotFoundException("Farm not found with id: 99"));

        mockMvc.perform(get("/api/equipment/farms/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Farm not found with id: 99"));
    }

    @Test
    void updateEquipment_shouldReturn200AndUpdatedEquipment() throws Exception {
        Equipment updated = new Equipment(
                "EQ-PUMP-001",
                "Updated Pump",
                EquipmentType.IRRIGATION_PUMP,
                "Grundfos",
                "CR 20-3",
                LocalDate.of(2025, 4, 1),
                EquipmentStatus.UNDER_MAINTENANCE,
                sampleFarm
        );
        updated.setId(10L);

        when(equipmentService.updateEquipment(eq(10L), any(Equipment.class))).thenReturn(updated);

        mockMvc.perform(put("/api/equipment/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "equipmentCode": "EQ-PUMP-001",
                                  "name": "Updated Pump",
                                  "type": "IRRIGATION_PUMP",
                                  "manufacturer": "Grundfos",
                                  "model": "CR 20-3",
                                  "installationDate": "2025-04-01",
                                  "status": "UNDER_MAINTENANCE",
                                  "farm": {
                                    "id": 1,
                                    "name": "Green Valley Farm",
                                    "location": "Kandy",
                                    "size": 25.50,
                                    "sizeUnit": "ACRES"
                                  }
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Updated Pump"))
                .andExpect(jsonPath("$.status").value("UNDER_MAINTENANCE"));

        verify(equipmentService).updateEquipment(eq(10L), any(Equipment.class));
    }

    @Test
    void deleteEquipment_whenExists_shouldReturn204NoContent() throws Exception {
        doNothing().when(equipmentService).deleteEquipment(10L);

        mockMvc.perform(delete("/api/equipment/10"))
                .andExpect(status().isNoContent());

        verify(equipmentService).deleteEquipment(10L);
    }

    @Test
    void deleteEquipment_whenNotFound_shouldReturn404() throws Exception {
        doThrow(new ResourceNotFoundException("Equipment not found with id: 99"))
                .when(equipmentService).deleteEquipment(99L);

        mockMvc.perform(delete("/api/equipment/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Equipment not found with id: 99"));
    }

    @Test
    void searchEquipmentByName_shouldReturnMatchingEquipment() throws Exception {
        when(equipmentService.searchEquipmentByName("pump")).thenReturn(List.of(sampleEquipment));

        mockMvc.perform(get("/api/equipment/search").param("name", "pump"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("North Field Irrigation Pump"));

        verify(equipmentService).searchEquipmentByName("pump");
    }

    @Test
    void getEquipmentByType_shouldReturnMatchingEquipment() throws Exception {
        when(equipmentService.getEquipmentByType(EquipmentType.IRRIGATION_PUMP)).thenReturn(List.of(sampleEquipment));

        mockMvc.perform(get("/api/equipment/type/IRRIGATION_PUMP"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("IRRIGATION_PUMP"));

        verify(equipmentService).getEquipmentByType(EquipmentType.IRRIGATION_PUMP);
    }

    @Test
    void getEquipmentByStatus_shouldReturnMatchingEquipment() throws Exception {
        when(equipmentService.getEquipmentByStatus(EquipmentStatus.ACTIVE)).thenReturn(List.of(sampleEquipment));

        mockMvc.perform(get("/api/equipment/status/ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));

        verify(equipmentService).getEquipmentByStatus(EquipmentStatus.ACTIVE);
    }

    @Configuration
    @EnableAutoConfiguration
    static class TestConfig {
    }
}
