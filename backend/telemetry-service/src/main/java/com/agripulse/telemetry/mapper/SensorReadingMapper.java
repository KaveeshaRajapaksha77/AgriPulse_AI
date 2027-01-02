package com.agripulse.telemetry.mapper;

import com.agripulse.telemetry.dto.SensorReadingRequest;
import com.agripulse.telemetry.dto.SensorReadingResponse;
import com.agripulse.telemetry.entity.SensorReading;
import org.springframework.stereotype.Component;

/**
 * Mapper converting between {@link SensorReading} entities and DTOs.
 */
@Component
public class SensorReadingMapper {

    public SensorReading toEntity(SensorReadingRequest request) {
        if (request == null) {
            return null;
        }
        SensorReading entity = new SensorReading();
        entity.setEquipmentId(request.getEquipmentId());
        entity.setTemperature(request.getTemperature());
        entity.setVibration(request.getVibration());
        entity.setPressure(request.getPressure());
        entity.setMotorCurrent(request.getMotorCurrent());
        entity.setWaterFlow(request.getWaterFlow());
        entity.setRecordedAt(request.getRecordedAt());
        return entity;
    }

    public SensorReadingResponse toResponse(SensorReading entity) {
        if (entity == null) {
            return null;
        }
        return new SensorReadingResponse(
                entity.getId(),
                entity.getEquipmentId(),
                entity.getTemperature(),
                entity.getVibration(),
                entity.getPressure(),
                entity.getMotorCurrent(),
                entity.getWaterFlow(),
                entity.getRecordedAt(),
                entity.getCreatedAt());
    }
}
