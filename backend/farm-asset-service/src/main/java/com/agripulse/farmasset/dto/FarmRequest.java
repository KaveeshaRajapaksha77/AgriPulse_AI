package com.agripulse.farmasset.dto;

import com.agripulse.farmasset.entity.FarmSizeUnit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class FarmRequest {

    @NotBlank(message = "Farm name is required")
    @Size(max = 150, message = "Farm name must not exceed 150 characters")
    private String name;

    @NotBlank(message = "Farm location is required")
    @Size(max = 255, message = "Farm location must not exceed 255 characters")
    private String location;

    @NotNull(message = "Farm size is required")
    @Positive(message = "Farm size must be greater than zero")
    private BigDecimal size;

    @NotNull(message = "Farm size unit is required")
    private FarmSizeUnit sizeUnit;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    public FarmRequest() {
    }

    public FarmRequest(String name, String location, BigDecimal size, FarmSizeUnit sizeUnit, String description) {
        this.name = name;
        this.location = location;
        this.size = size;
        this.sizeUnit = sizeUnit;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public BigDecimal getSize() {
        return size;
    }

    public void setSize(BigDecimal size) {
        this.size = size;
    }

    public FarmSizeUnit getSizeUnit() {
        return sizeUnit;
    }

    public void setSizeUnit(FarmSizeUnit sizeUnit) {
        this.sizeUnit = sizeUnit;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
