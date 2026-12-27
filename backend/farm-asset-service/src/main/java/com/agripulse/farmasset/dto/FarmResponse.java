package com.agripulse.farmasset.dto;

import com.agripulse.farmasset.entity.FarmSizeUnit;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class FarmResponse {

    private Long id;
    private String name;
    private String location;
    private BigDecimal size;
    private FarmSizeUnit sizeUnit;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public FarmResponse() {
    }

    public FarmResponse(
            Long id,
            String name,
            String location,
            BigDecimal size,
            FarmSizeUnit sizeUnit,
            String description,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.size = size;
        this.sizeUnit = sizeUnit;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
