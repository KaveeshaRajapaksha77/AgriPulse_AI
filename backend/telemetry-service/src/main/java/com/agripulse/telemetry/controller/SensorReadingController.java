package com.agripulse.telemetry.controller;

import com.agripulse.telemetry.dto.SensorReadingRequest;
import com.agripulse.telemetry.dto.SensorReadingResponse;
import com.agripulse.telemetry.entity.SensorReading;
import com.agripulse.telemetry.mapper.SensorReadingMapper;
import com.agripulse.telemetry.service.SensorReadingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REST controller for ingesting and querying equipment sensor readings.
 */
@RestController
@RequestMapping("/api/telemetry")
public class SensorReadingController {

    private final SensorReadingService sensorReadingService;
    private final SensorReadingMapper sensorReadingMapper;

    public SensorReadingController(
            SensorReadingService sensorReadingService,
            SensorReadingMapper sensorReadingMapper) {
        this.sensorReadingService = sensorReadingService;
        this.sensorReadingMapper = sensorReadingMapper;
    }

    /**
     * Creates a new sensor reading.
     *
     * @param request the validated sensor reading request payload
     * @return the created sensor reading with HTTP 201 Created
     */
    @PostMapping("/readings")
    public ResponseEntity<SensorReadingResponse> createReading(
            @Valid @RequestBody SensorReadingRequest request) {
        SensorReading entity = sensorReadingMapper.toEntity(request);
        SensorReading saved = sensorReadingService.createReading(entity);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sensorReadingMapper.toResponse(saved));
    }

    /**
     * Retrieves all sensor readings.
     *
     * @return list of all sensor readings
     */
    @GetMapping("/readings")
    public ResponseEntity<List<SensorReadingResponse>> getAllReadings() {
        List<SensorReadingResponse> responses = sensorReadingService.getAllReadings()
                .stream()
                .map(sensorReadingMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    /**
     * Retrieves a single sensor reading by its ID.
     *
     * @param id the sensor reading ID
     * @return the matching sensor reading
     */
    @GetMapping("/readings/{id}")
    public ResponseEntity<SensorReadingResponse> getReadingById(@PathVariable Long id) {
        SensorReading reading = sensorReadingService.getReadingById(id);
        return ResponseEntity.ok(sensorReadingMapper.toResponse(reading));
    }

    /**
     * Retrieves paginated sensor readings for a specific equipment ID.
     *
     * @param equipmentId the equipment ID
     * @param page        zero-based page index (default 0)
     * @param size        page size (default 10)
     * @return a page of sensor readings for the given equipment
     */
    @GetMapping("/equipment/{equipmentId}/readings")
    public ResponseEntity<Page<SensorReadingResponse>> getReadingsByEquipmentId(
            @PathVariable Long equipmentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<SensorReadingResponse> responsePage = sensorReadingService
                .getReadingsByEquipmentId(equipmentId, pageable)
                .map(sensorReadingMapper::toResponse);
        return ResponseEntity.ok(responsePage);
    }

    /**
     * Retrieves the latest sensor reading for a specific equipment ID.
     *
     * @param equipmentId the equipment ID
     * @return the most recent sensor reading for the given equipment
     */
    @GetMapping("/equipment/{equipmentId}/readings/latest")
    public ResponseEntity<SensorReadingResponse> getLatestReadingByEquipmentId(
            @PathVariable Long equipmentId) {
        SensorReading latest = sensorReadingService.getLatestReadingByEquipmentId(equipmentId);
        return ResponseEntity.ok(sensorReadingMapper.toResponse(latest));
    }

    /**
     * Retrieves sensor readings for a specific equipment ID within an ISO date-time range.
     *
     * @param equipmentId the equipment ID
     * @param start       start of the date-time range (ISO-8601)
     * @param end         end of the date-time range (ISO-8601)
     * @return list of sensor readings within the specified range
     */
    @GetMapping("/equipment/{equipmentId}/readings/range")
    public ResponseEntity<List<SensorReadingResponse>> getReadingsByEquipmentIdAndDateRange(
            @PathVariable Long equipmentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        List<SensorReadingResponse> responses = sensorReadingService
                .getReadingsByEquipmentIdAndDateRange(equipmentId, start, end)
                .stream()
                .map(sensorReadingMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    /**
     * Deletes a sensor reading by its ID.
     *
     * @param id the sensor reading ID
     * @return HTTP 204 No Content
     */
    @DeleteMapping("/readings/{id}")
    public ResponseEntity<Void> deleteReading(@PathVariable Long id) {
        sensorReadingService.deleteReading(id);
        return ResponseEntity.noContent().build();
    }
}
