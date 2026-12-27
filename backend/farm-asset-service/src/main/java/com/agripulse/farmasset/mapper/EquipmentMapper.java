package com.agripulse.farmasset.mapper;

import com.agripulse.farmasset.dto.EquipmentRequest;
import com.agripulse.farmasset.dto.EquipmentResponse;
import com.agripulse.farmasset.entity.Equipment;
import com.agripulse.farmasset.entity.Farm;
import org.springframework.stereotype.Component;

@Component
public class EquipmentMapper {

    public Equipment toEntity(EquipmentRequest request) {
        if (request == null) {
            return null;
        }
        Equipment equipment = new Equipment();
        equipment.setEquipmentCode(request.getEquipmentCode());
        equipment.setName(request.getName());
        equipment.setType(request.getType());
        equipment.setManufacturer(request.getManufacturer());
        equipment.setModel(request.getModel());
        equipment.setInstallationDate(request.getInstallationDate());
        equipment.setStatus(request.getStatus());
        return equipment;
    }

    public void updateEntity(EquipmentRequest request, Equipment equipment) {
        if (request == null || equipment == null) {
            return;
        }
        equipment.setEquipmentCode(request.getEquipmentCode());
        equipment.setName(request.getName());
        equipment.setType(request.getType());
        equipment.setManufacturer(request.getManufacturer());
        equipment.setModel(request.getModel());
        equipment.setInstallationDate(request.getInstallationDate());
        equipment.setStatus(request.getStatus());
    }

    public EquipmentResponse toResponse(Equipment equipment) {
        if (equipment == null) {
            return null;
        }
        Farm farm = equipment.getFarm();
        Long farmId = farm != null ? farm.getId() : null;
        String farmName = farm != null ? farm.getName() : null;

        return new EquipmentResponse(
                equipment.getId(),
                equipment.getEquipmentCode(),
                equipment.getName(),
                equipment.getType(),
                equipment.getManufacturer(),
                equipment.getModel(),
                equipment.getInstallationDate(),
                equipment.getStatus(),
                farmId,
                farmName,
                equipment.getCreatedAt(),
                equipment.getUpdatedAt()
        );
    }
}
