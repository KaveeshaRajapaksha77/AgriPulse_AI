package com.agripulse.farmasset.service;

import com.agripulse.farmasset.dto.EquipmentRequest;
import com.agripulse.farmasset.dto.EquipmentResponse;
import com.agripulse.farmasset.entity.Equipment;
import com.agripulse.farmasset.entity.EquipmentStatus;
import com.agripulse.farmasset.entity.EquipmentType;
import com.agripulse.farmasset.entity.Farm;
import com.agripulse.farmasset.exception.ResourceNotFoundException;
import com.agripulse.farmasset.mapper.EquipmentMapper;
import com.agripulse.farmasset.repository.EquipmentRepository;
import com.agripulse.farmasset.repository.FarmRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final FarmRepository farmRepository;
    private final EquipmentMapper equipmentMapper;

    public EquipmentService(
            EquipmentRepository equipmentRepository,
            FarmRepository farmRepository,
            EquipmentMapper equipmentMapper) {
        this.equipmentRepository = equipmentRepository;
        this.farmRepository = farmRepository;
        this.equipmentMapper = equipmentMapper;
    }

    @Transactional
    public EquipmentResponse createEquipment(Long farmId, EquipmentRequest request) {
        Farm farm = farmRepository.findById(farmId)
                .orElseThrow(() -> new ResourceNotFoundException("Farm not found with id: " + farmId));

        if (equipmentRepository.existsByEquipmentCode(request.getEquipmentCode())) {
            throw new IllegalArgumentException("Equipment code already exists: " + request.getEquipmentCode());
        }

        Equipment equipment = equipmentMapper.toEntity(request);
        equipment.setFarm(farm);
        Equipment savedEquipment = equipmentRepository.save(equipment);
        return equipmentMapper.toResponse(savedEquipment);
    }

    @Transactional(readOnly = true)
    public List<EquipmentResponse> getAllEquipment() {
        return equipmentRepository.findAll().stream()
                .map(equipmentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EquipmentResponse getEquipmentById(Long id) {
        Equipment equipment = findEquipmentEntityById(id);
        return equipmentMapper.toResponse(equipment);
    }

    @Transactional(readOnly = true)
    public List<EquipmentResponse> getEquipmentByFarmId(Long farmId) {
        if (!farmRepository.existsById(farmId)) {
            throw new ResourceNotFoundException("Farm not found with id: " + farmId);
        }
        return equipmentRepository.findByFarmId(farmId).stream()
                .map(equipmentMapper::toResponse)
                .toList();
    }

    @Transactional
    public EquipmentResponse updateEquipment(Long id, EquipmentRequest request) {
        Equipment existingEquipment = findEquipmentEntityById(id);

        String newCode = request.getEquipmentCode();
        if (!existingEquipment.getEquipmentCode().equals(newCode)
                && equipmentRepository.existsByEquipmentCode(newCode)) {
            throw new IllegalArgumentException("Equipment code already exists: " + newCode);
        }

        equipmentMapper.updateEntity(request, existingEquipment);
        Equipment updatedEquipment = equipmentRepository.saveAndFlush(existingEquipment);
        return equipmentMapper.toResponse(updatedEquipment);
    }

    @Transactional
    public void deleteEquipment(Long id) {
        Equipment existingEquipment = findEquipmentEntityById(id);
        equipmentRepository.delete(existingEquipment);
    }

    @Transactional(readOnly = true)
    public List<EquipmentResponse> searchEquipmentByName(String name) {
        return equipmentRepository.findByNameContainingIgnoreCase(name).stream()
                .map(equipmentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EquipmentResponse> getEquipmentByType(EquipmentType type) {
        return equipmentRepository.findByType(type).stream()
                .map(equipmentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EquipmentResponse> getEquipmentByStatus(EquipmentStatus status) {
        return equipmentRepository.findByStatus(status).stream()
                .map(equipmentMapper::toResponse)
                .toList();
    }

    private Equipment findEquipmentEntityById(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found with id: " + id));
    }
}
