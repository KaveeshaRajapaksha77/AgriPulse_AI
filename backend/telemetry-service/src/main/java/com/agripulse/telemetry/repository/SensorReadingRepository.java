package com.agripulse.telemetry.repository;

import com.agripulse.telemetry.entity.SensorReading;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for managing {@link SensorReading} entities.
 */
public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {

    List<SensorReading> findByEquipmentId(Long equipmentId);

    Page<SensorReading> findByEquipmentId(Long equipmentId, Pageable pageable);

    Optional<SensorReading> findTopByEquipmentIdOrderByRecordedAtDesc(Long equipmentId);

    List<SensorReading> findByEquipmentIdAndRecordedAtBetween(
            Long equipmentId,
            LocalDateTime start,
            LocalDateTime end);

    boolean existsByEquipmentId(Long equipmentId);
}
