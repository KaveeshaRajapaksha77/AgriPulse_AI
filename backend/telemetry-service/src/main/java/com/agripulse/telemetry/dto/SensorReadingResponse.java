package com.agripulse.telemetry.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response payload representing a persisted sensor reading.
 */
public class SensorReadingResponse {

    private Long id;
    private Long equipmentId;
    private BigDecimal temperature;
    private BigDecimal vibration;
    private BigDecimal pressure;
    private BigDecimal motorCurrent;
    private BigDecimal waterFlow;
    private LocalDateTime recordedAt;
    private LocalDateTime createdAt;

    public SensorReadingResponse() {
    }

    public SensorReadingResponse(
            Long id,
            Long equipmentId,
            BigDecimal temperature,
            BigDecimal vibration,
            BigDecimal pressure,
            BigDecimal motorCurrent,
            BigDecimal waterFlow,
            LocalDateTime recordedAt,
            LocalDateTime createdAt) {
        this.id = id;
        this.equipmentId = equipmentId;
        this.temperature = temperature;
        this.vibration = vibration;
        this.pressure = pressure;
        this.motorCurrent = motorCurrent;
        this.waterFlow = waterFlow;
        this.recordedAt = recordedAt;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Long equipmentId) {
        this.equipmentId = equipmentId;
    }

    public BigDecimal getTemperature() {
        return temperature;
    }

    public void setTemperature(BigDecimal temperature) {
        this.temperature = temperature;
    }

    public BigDecimal getVibration() {
        return vibration;
    }

    public void setVibration(BigDecimal vibration) {
        this.vibration = vibration;
    }

    public BigDecimal getPressure() {
        return pressure;
    }

    public void setPressure(BigDecimal pressure) {
        this.pressure = pressure;
    }

    public BigDecimal getMotorCurrent() {
        return motorCurrent;
    }

    public void setMotorCurrent(BigDecimal motorCurrent) {
        this.motorCurrent = motorCurrent;
    }

    public BigDecimal getWaterFlow() {
        return waterFlow;
    }

    public void setWaterFlow(BigDecimal waterFlow) {
        this.waterFlow = waterFlow;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
