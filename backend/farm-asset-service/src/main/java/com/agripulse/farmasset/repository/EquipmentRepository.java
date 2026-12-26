package com.agripulse.farmasset.repository;

import com.agripulse.farmasset.entity.Equipment;
import com.agripulse.farmasset.entity.EquipmentStatus;
import com.agripulse.farmasset.entity.EquipmentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    Optional<Equipment> findByEquipmentCode(String equipmentCode);

    List<Equipment> findByFarmId(Long farmId);

    List<Equipment> findByNameContainingIgnoreCase(String name);

    List<Equipment> findByType(EquipmentType type);

    List<Equipment> findByStatus(EquipmentStatus status);

    boolean existsByEquipmentCode(String equipmentCode);
}
