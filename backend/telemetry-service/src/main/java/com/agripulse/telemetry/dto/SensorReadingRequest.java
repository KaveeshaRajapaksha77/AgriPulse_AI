package com.agripulse.telemetry.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Request payload for creating a sensor reading.
 */
public class SensorReadingRequest {

    @NotNull(message = "Equipment ID is required")
    @Positive(message = "Equipment ID must be positive")
    private Long equipmentId;

    @NotNull(message = "Temperature is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Temperature must not be negative")
    private BigDecimal temperature;

    @NotNull(message = "Vibration is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Vibration must not be negative")
    private BigDecimal vibration;

    @NotNull(message = "Pressure is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Pressure must not be negative")
    private BigDecimal pressure;

    @NotNull(message = "Motor current is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Motor current must not be negative")
    private BigDecimal motorCurrent;

    @NotNull(message = "Water flow is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Water flow must not be negative")
    private BigDecimal waterFlow;

    private LocalDateTime recordedAt;

    public SensorReadingRequest() {
    }

    public SensorReadingRequest(
            Long equipmentId,
            BigDecimal temperature,
            BigDecimal vibration,
            BigDecimal pressure,
            BigDecimal motorCurrent,
            BigDecimal waterFlow,
            LocalDateTime recordedAt) {
        this.equipmentId = equipmentId;
        this.temperature = temperature;
        this.vibration = vibration;
        this.pressure = pressure;
        this.motorCurrent = motorCurrent;
        this.waterFlow = waterFlow;
        this.recordedAt = recordedAt;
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
}
