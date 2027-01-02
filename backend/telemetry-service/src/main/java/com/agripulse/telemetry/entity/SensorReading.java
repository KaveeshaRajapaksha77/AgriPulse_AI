package com.agripulse.telemetry.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sensor_readings")
public class SensorReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Equipment ID is required")
    @Positive(message = "Equipment ID must be positive")
    @Column(name = "equipment_id", nullable = false)
    private Long equipmentId;

    @NotNull(message = "Temperature is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Temperature must not be negative")
    @Column(name = "temperature", nullable = false, precision = 10, scale = 2)
    private BigDecimal temperature;

    @NotNull(message = "Vibration is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Vibration must not be negative")
    @Column(name = "vibration", nullable = false, precision = 10, scale = 2)
    private BigDecimal vibration;

    @NotNull(message = "Pressure is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Pressure must not be negative")
    @Column(name = "pressure", nullable = false, precision = 10, scale = 2)
    private BigDecimal pressure;

    @NotNull(message = "Motor current is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Motor current must not be negative")
    @Column(name = "motor_current", nullable = false, precision = 10, scale = 2)
    private BigDecimal motorCurrent;

    @NotNull(message = "Water flow is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Water flow must not be negative")
    @Column(name = "water_flow", nullable = false, precision = 10, scale = 2)
    private BigDecimal waterFlow;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public SensorReading() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (this.recordedAt == null) {
            this.recordedAt = now;
        }
        this.createdAt = now;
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
