package com.agripulse.farmasset.dto;

import com.agripulse.farmasset.entity.EquipmentStatus;
import com.agripulse.farmasset.entity.EquipmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class EquipmentRequest {

    @NotBlank(message = "Equipment code is required")
    @Size(max = 50, message = "Equipment code must not exceed 50 characters")
    private String equipmentCode;

    @NotBlank(message = "Equipment name is required")
    @Size(max = 150, message = "Equipment name must not exceed 150 characters")
    private String name;

    @NotNull(message = "Equipment type is required")
    private EquipmentType type;

    @Size(max = 100, message = "Manufacturer must not exceed 100 characters")
    private String manufacturer;

    @Size(max = 100, message = "Model must not exceed 100 characters")
    private String model;

    private LocalDate installationDate;

    @NotNull(message = "Equipment status is required")
    private EquipmentStatus status;

    public EquipmentRequest() {
    }

    public EquipmentRequest(
            String equipmentCode,
            String name,
            EquipmentType type,
            String manufacturer,
            String model,
            LocalDate installationDate,
            EquipmentStatus status) {
        this.equipmentCode = equipmentCode;
        this.name = name;
        this.type = type;
        this.manufacturer = manufacturer;
        this.model = model;
        this.installationDate = installationDate;
        this.status = status;
    }

    public String getEquipmentCode() {
        return equipmentCode;
    }

    public void setEquipmentCode(String equipmentCode) {
        this.equipmentCode = equipmentCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public EquipmentType getType() {
        return type;
    }

    public void setType(EquipmentType type) {
        this.type = type;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public LocalDate getInstallationDate() {
        return installationDate;
    }

    public void setInstallationDate(LocalDate installationDate) {
        this.installationDate = installationDate;
    }

    public EquipmentStatus getStatus() {
        return status;
    }

    public void setStatus(EquipmentStatus status) {
        this.status = status;
    }
}
