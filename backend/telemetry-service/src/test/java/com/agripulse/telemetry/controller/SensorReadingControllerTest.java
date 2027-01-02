package com.agripulse.telemetry.controller;

import com.agripulse.telemetry.dto.SensorReadingRequest;
import com.agripulse.telemetry.dto.SensorReadingResponse;
import com.agripulse.telemetry.entity.SensorReading;
import com.agripulse.telemetry.mapper.SensorReadingMapper;
import com.agripulse.telemetry.service.SensorReadingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SensorReadingController.class)
class SensorReadingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SensorReadingService sensorReadingService;

    @MockitoBean
    private SensorReadingMapper sensorReadingMapper;

    private SensorReading createSampleEntity(Long id, Long equipmentId, LocalDateTime recordedAt) {
        SensorReading entity = new SensorReading();
        entity.setId(id);
        entity.setEquipmentId(equipmentId);
        entity.setTemperature(new BigDecimal("68.50"));
        entity.setVibration(new BigDecimal("2.35"));
        entity.setPressure(new BigDecimal("310.75"));
        entity.setMotorCurrent(new BigDecimal("14.20"));
        entity.setWaterFlow(new BigDecimal("125.40"));
        entity.setRecordedAt(recordedAt);
        entity.setCreatedAt(recordedAt);
        return entity;
    }

    private SensorReadingResponse createSampleResponse(Long id, Long equipmentId, LocalDateTime recordedAt) {
        return new SensorReadingResponse(
                id,
                equipmentId,
                new BigDecimal("68.50"),
                new BigDecimal("2.35"),
                new BigDecimal("310.75"),
                new BigDecimal("14.20"),
                new BigDecimal("125.40"),
                recordedAt,
                recordedAt);
    }

    @Test
    void createReading_withValidRequest_shouldReturnCreated() throws Exception {
        LocalDateTime recordedAt = LocalDateTime.of(2027, 1, 2, 10, 0);
        SensorReading entity = createSampleEntity(null, 101L, recordedAt);
        SensorReading saved = createSampleEntity(1L, 101L, recordedAt);
        SensorReadingResponse response = createSampleResponse(1L, 101L, recordedAt);

        when(sensorReadingMapper.toEntity(any(SensorReadingRequest.class))).thenReturn(entity);
        when(sensorReadingService.createReading(entity)).thenReturn(saved);
        when(sensorReadingMapper.toResponse(saved)).thenReturn(response);

        String requestJson = """
                {
                  "equipmentId": 101,
                  "temperature": 68.50,
                  "vibration": 2.35,
                  "pressure": 310.75,
                  "motorCurrent": 14.20,
                  "waterFlow": 125.40,
                  "recordedAt": "2027-01-02T10:00:00"
                }
                """;

        mockMvc.perform(post("/api/telemetry/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.equipmentId").value(101))
                .andExpect(jsonPath("$.temperature").value(68.50))
                .andExpect(jsonPath("$.vibration").value(2.35))
                .andExpect(jsonPath("$.pressure").value(310.75))
                .andExpect(jsonPath("$.motorCurrent").value(14.20))
                .andExpect(jsonPath("$.waterFlow").value(125.40));

        verify(sensorReadingMapper).toEntity(any(SensorReadingRequest.class));
        verify(sensorReadingService).createReading(entity);
        verify(sensorReadingMapper).toResponse(saved);
    }

    @Test
    void createReading_withInvalidRequest_shouldReturnBadRequest() throws Exception {
        String invalidJson = """
                {
                  "equipmentId": -5,
                  "temperature": -10.0,
                  "vibration": 2.35,
                  "pressure": 310.75,
                  "motorCurrent": 14.20,
                  "waterFlow": 125.40
                }
                """;

        mockMvc.perform(post("/api/telemetry/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(sensorReadingService, never()).createReading(any());
    }

    @Test
    void getAllReadings_shouldReturnOkWithList() throws Exception {
        LocalDateTime t1 = LocalDateTime.of(2027, 1, 2, 9, 0);
        LocalDateTime t2 = LocalDateTime.of(2027, 1, 2, 10, 0);
        SensorReading e1 = createSampleEntity(1L, 101L, t1);
        SensorReading e2 = createSampleEntity(2L, 102L, t2);
        SensorReadingResponse r1 = createSampleResponse(1L, 101L, t1);
        SensorReadingResponse r2 = createSampleResponse(2L, 102L, t2);

        when(sensorReadingService.getAllReadings()).thenReturn(List.of(e1, e2));
        when(sensorReadingMapper.toResponse(e1)).thenReturn(r1);
        when(sensorReadingMapper.toResponse(e2)).thenReturn(r2);

        mockMvc.perform(get("/api/telemetry/readings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].equipmentId").value(101))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].equipmentId").value(102));

        verify(sensorReadingService).getAllReadings();
    }

    @Test
    void getReadingById_whenFound_shouldReturnOk() throws Exception {
        LocalDateTime now = LocalDateTime.of(2027, 1, 2, 10, 0);
        SensorReading entity = createSampleEntity(1L, 101L, now);
        SensorReadingResponse response = createSampleResponse(1L, 101L, now);

        when(sensorReadingService.getReadingById(1L)).thenReturn(entity);
        when(sensorReadingMapper.toResponse(entity)).thenReturn(response);

        mockMvc.perform(get("/api/telemetry/readings/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.equipmentId").value(101))
                .andExpect(jsonPath("$.temperature").value(68.50));

        verify(sensorReadingService).getReadingById(1L);
        verify(sensorReadingMapper).toResponse(entity);
    }

    @Test
    void getReadingsByEquipmentId_shouldReturnOkWithPage() throws Exception {
        LocalDateTime now = LocalDateTime.of(2027, 1, 2, 10, 0);
        Pageable pageable = PageRequest.of(0, 10);
        SensorReading entity = createSampleEntity(1L, 101L, now);
        SensorReadingResponse response = createSampleResponse(1L, 101L, now);
        Page<SensorReading> page = new PageImpl<>(List.of(entity), pageable, 1);

        when(sensorReadingService.getReadingsByEquipmentId(101L, pageable)).thenReturn(page);
        when(sensorReadingMapper.toResponse(entity)).thenReturn(response);

        mockMvc.perform(get("/api/telemetry/equipment/{equipmentId}/readings", 101L)
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].equipmentId").value(101));

        verify(sensorReadingService).getReadingsByEquipmentId(101L, pageable);
    }

    @Test
    void getLatestReadingByEquipmentId_shouldReturnOk() throws Exception {
        LocalDateTime latestTime = LocalDateTime.of(2027, 1, 2, 12, 0);
        SensorReading latest = createSampleEntity(5L, 101L, latestTime);
        SensorReadingResponse response = createSampleResponse(5L, 101L, latestTime);

        when(sensorReadingService.getLatestReadingByEquipmentId(101L)).thenReturn(latest);
        when(sensorReadingMapper.toResponse(latest)).thenReturn(response);

        mockMvc.perform(get("/api/telemetry/equipment/{equipmentId}/readings/latest", 101L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.equipmentId").value(101));

        verify(sensorReadingService).getLatestReadingByEquipmentId(101L);
        verify(sensorReadingMapper).toResponse(latest);
    }

    @Test
    void getReadingsByEquipmentIdAndDateRange_shouldReturnOkWithList() throws Exception {
        LocalDateTime start = LocalDateTime.of(2027, 1, 2, 8, 0);
        LocalDateTime end = LocalDateTime.of(2027, 1, 2, 12, 0);
        SensorReading entity = createSampleEntity(1L, 101L, LocalDateTime.of(2027, 1, 2, 9, 0));
        SensorReadingResponse response = createSampleResponse(1L, 101L, LocalDateTime.of(2027, 1, 2, 9, 0));

        when(sensorReadingService.getReadingsByEquipmentIdAndDateRange(101L, start, end))
                .thenReturn(List.of(entity));
        when(sensorReadingMapper.toResponse(entity)).thenReturn(response);

        mockMvc.perform(get("/api/telemetry/equipment/{equipmentId}/readings/range", 101L)
                        .param("start", "2027-01-02T08:00:00")
                        .param("end", "2027-01-02T12:00:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].equipmentId").value(101));

        verify(sensorReadingService).getReadingsByEquipmentIdAndDateRange(101L, start, end);
    }

    @Test
    void deleteReading_shouldReturnNoContent() throws Exception {
        doNothing().when(sensorReadingService).deleteReading(1L);

        mockMvc.perform(delete("/api/telemetry/readings/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(sensorReadingService).deleteReading(1L);
    }
}
