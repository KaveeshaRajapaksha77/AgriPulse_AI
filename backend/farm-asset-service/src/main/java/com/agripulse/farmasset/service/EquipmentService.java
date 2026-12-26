package com.agripulse.farmasset.service;

import com.agripulse.farmasset.entity.Equipment;
import com.agripulse.farmasset.entity.EquipmentStatus;
import com.agripulse.farmasset.entity.EquipmentType;
import com.agripulse.farmasset.entity.Farm;
import com.agripulse.farmasset.exception.ResourceNotFoundException;
import com.agripulse.farmasset.repository.EquipmentRepository;
import com.agripulse.farmasset.repository.FarmRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final FarmRepository farmRepository;

    public EquipmentService(EquipmentRepository equipmentRepository, FarmRepository farmRepository) {
        this.equipmentRepository = equipmentRepository;
        this.farmRepository = farmRepository;
    }

    @Transactional
    public Equipment createEquipment(Long farmId, Equipment equipment) {
        Farm farm = farmRepository.findById(farmId)
                .orElseThrow(() -> new ResourceNotFoundException("Farm not found with id: " + farmId));

        if (equipmentRepository.existsByEquipmentCode(equipment.getEquipmentCode())) {
            throw new IllegalArgumentException("Equipment code already exists: " + equipment.getEquipmentCode());
        }

        equipment.setFarm(farm);
        return equipmentRepository.save(equipment);
    }

    @Transactional(readOnly = true)
    public List<Equipment> getAllEquipment() {
        return equipmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Equipment getEquipmentById(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Equipment> getEquipmentByFarmId(Long farmId) {
        if (!farmRepository.existsById(farmId)) {
            throw new ResourceNotFoundException("Farm not found with id: " + farmId);
        }
        return equipmentRepository.findByFarmId(farmId);
    }

    @Transactional
    public Equipment updateEquipment(Long id, Equipment updatedEquipment) {
        Equipment existingEquipment = getEquipmentById(id);

        String newCode = updatedEquipment.getEquipmentCode();
        if (!existingEquipment.getEquipmentCode().equals(newCode)
                && equipmentRepository.existsByEquipmentCode(newCode)) {
            throw new IllegalArgumentException("Equipment code already exists: " + newCode);
        }

        existingEquipment.setEquipmentCode(newCode);
        existingEquipment.setName(updatedEquipment.getName());
        existingEquipment.setType(updatedEquipment.getType());
        existingEquipment.setManufacturer(updatedEquipment.getManufacturer());
        existingEquipment.setModel(updatedEquipment.getModel());
        existingEquipment.setInstallationDate(updatedEquipment.getInstallationDate());
        existingEquipment.setStatus(updatedEquipment.getStatus());

        return equipmentRepository.save(existingEquipment);
    }

    @Transactional
    public void deleteEquipment(Long id) {
        Equipment existingEquipment = getEquipmentById(id);
        equipmentRepository.delete(existingEquipment);
    }

    @Transactional(readOnly = true)
    public List<Equipment> searchEquipmentByName(String name) {
        return equipmentRepository.findByNameContainingIgnoreCase(name);
    }

    @Transactional(readOnly = true)
    public List<Equipment> getEquipmentByType(EquipmentType type) {
        return equipmentRepository.findByType(type);
    }

    @Transactional(readOnly = true)
    public List<Equipment> getEquipmentByStatus(EquipmentStatus status) {
        return equipmentRepository.findByStatus(status);
    }
}
