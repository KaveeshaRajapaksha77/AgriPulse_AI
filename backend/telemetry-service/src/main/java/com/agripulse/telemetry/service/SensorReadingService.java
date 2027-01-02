package com.agripulse.telemetry.service;

import com.agripulse.telemetry.entity.SensorReading;
import com.agripulse.telemetry.exception.ResourceNotFoundException;
import com.agripulse.telemetry.repository.SensorReadingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service layer for managing equipment sensor readings.
 */
@Service
@Transactional(readOnly = true)
public class SensorReadingService {

    private final SensorReadingRepository sensorReadingRepository;

    public SensorReadingService(SensorReadingRepository sensorReadingRepository) {
        this.sensorReadingRepository = sensorReadingRepository;
    }

    @Transactional
    public SensorReading createReading(SensorReading sensorReading) {
        return sensorReadingRepository.save(sensorReading);
    }

    public List<SensorReading> getAllReadings() {
        return sensorReadingRepository.findAll();
    }

    public SensorReading getReadingById(Long id) {
        return sensorReadingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor reading not found with id: " + id));
    }

    public List<SensorReading> getReadingsByEquipmentId(Long equipmentId) {
        return sensorReadingRepository.findByEquipmentId(equipmentId);
    }

    public Page<SensorReading> getReadingsByEquipmentId(Long equipmentId, Pageable pageable) {
        return sensorReadingRepository.findByEquipmentId(equipmentId, pageable);
    }

    public SensorReading getLatestReadingByEquipmentId(Long equipmentId) {
        return sensorReadingRepository.findTopByEquipmentIdOrderByRecordedAtDesc(equipmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No sensor readings found for equipment id: " + equipmentId));
    }

    public List<SensorReading> getReadingsByEquipmentIdAndDateRange(
            Long equipmentId,
            LocalDateTime start,
            LocalDateTime end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end timestamps must not be null");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start timestamp must not be after end timestamp");
        }
        return sensorReadingRepository.findByEquipmentIdAndRecordedAtBetween(equipmentId, start, end);
    }

    @Transactional
    public void deleteReading(Long id) {
        SensorReading reading = getReadingById(id);
        sensorReadingRepository.delete(reading);
    }
}
