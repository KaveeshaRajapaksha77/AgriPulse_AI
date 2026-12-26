package com.agripulse.farmasset.service;

import com.agripulse.farmasset.entity.Equipment;
import com.agripulse.farmasset.entity.EquipmentStatus;
import com.agripulse.farmasset.entity.EquipmentType;
import com.agripulse.farmasset.entity.Farm;
import com.agripulse.farmasset.entity.FarmSizeUnit;
import com.agripulse.farmasset.exception.ResourceNotFoundException;
import com.agripulse.farmasset.repository.EquipmentRepository;
import com.agripulse.farmasset.repository.FarmRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipmentServiceTest {

    @Mock
    private EquipmentRepository equipmentRepository;

    @Mock
    private FarmRepository farmRepository;

    @InjectMocks
    private EquipmentService equipmentService;

    private Farm sampleFarm;
    private Equipment sampleEquipment;

    @BeforeEach
    void setUp() {
        sampleFarm = new Farm(
                "Green Valley Farm",
                "Kandy",
                new BigDecimal("25.50"),
                FarmSizeUnit.ACRES,
                "Irrigated vegetable farm"
        );
        sampleFarm.setId(1L);

        sampleEquipment = new Equipment(
                "EQ-PUMP-001",
                "North Field Irrigation Pump",
                EquipmentType.IRRIGATION_PUMP,
                "Grundfos",
                "CR 15-3",
                LocalDate.of(2025, 3, 15),
                EquipmentStatus.ACTIVE,
                sampleFarm
        );
        sampleEquipment.setId(10L);
        sampleEquipment.setCreatedAt(LocalDateTime.of(2026, 12, 18, 9, 0));
        sampleEquipment.setUpdatedAt(LocalDateTime.of(2026, 12, 18, 9, 0));
    }

    @Test
    void createEquipment_whenFarmExists_shouldSaveAndReturnEquipment() {
        when(farmRepository.findById(1L)).thenReturn(Optional.of(sampleFarm));
        when(equipmentRepository.existsByEquipmentCode("EQ-PUMP-001")).thenReturn(false);
        when(equipmentRepository.save(sampleEquipment)).thenReturn(sampleEquipment);

        Equipment result = equipmentService.createEquipment(1L, sampleEquipment);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("EQ-PUMP-001", result.getEquipmentCode());
        assertEquals(sampleFarm, result.getFarm());
        verify(farmRepository).findById(1L);
        verify(equipmentRepository).existsByEquipmentCode("EQ-PUMP-001");
        verify(equipmentRepository).save(sampleEquipment);
    }

    @Test
    void createEquipment_whenFarmDoesNotExist_shouldThrowResourceNotFoundException() {
        when(farmRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> equipmentService.createEquipment(99L, sampleEquipment)
        );

        assertEquals("Farm not found with id: 99", exception.getMessage());
        verify(farmRepository).findById(99L);
        verify(equipmentRepository, never()).save(any(Equipment.class));
    }

    @Test
    void createEquipment_whenEquipmentCodeExists_shouldThrowIllegalArgumentException() {
        when(farmRepository.findById(1L)).thenReturn(Optional.of(sampleFarm));
        when(equipmentRepository.existsByEquipmentCode("EQ-PUMP-001")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> equipmentService.createEquipment(1L, sampleEquipment)
        );

        assertEquals("Equipment code already exists: EQ-PUMP-001", exception.getMessage());
        verify(equipmentRepository, never()).save(any(Equipment.class));
    }

    @Test
    void getAllEquipment_shouldReturnListOfEquipment() {
        Equipment tractor = new Equipment(
                "EQ-TRAC-002",
                "Utility Tractor",
                EquipmentType.TRACTOR,
                "John Deere",
                "5050D",
                LocalDate.of(2024, 7, 1),
                EquipmentStatus.ACTIVE,
                sampleFarm
        );
        when(equipmentRepository.findAll()).thenReturn(List.of(sampleEquipment, tractor));

        List<Equipment> result = equipmentService.getAllEquipment();

        assertEquals(2, result.size());
        assertEquals("EQ-PUMP-001", result.get(0).getEquipmentCode());
        assertEquals("EQ-TRAC-002", result.get(1).getEquipmentCode());
        verify(equipmentRepository).findAll();
    }

    @Test
    void getEquipmentById_whenExists_shouldReturnEquipment() {
        when(equipmentRepository.findById(10L)).thenReturn(Optional.of(sampleEquipment));

        Equipment result = equipmentService.getEquipmentById(10L);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("North Field Irrigation Pump", result.getName());
        verify(equipmentRepository).findById(10L);
    }

    @Test
    void getEquipmentById_whenNotFound_shouldThrowResourceNotFoundException() {
        when(equipmentRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> equipmentService.getEquipmentById(99L)
        );

        assertEquals("Equipment not found with id: 99", exception.getMessage());
        verify(equipmentRepository).findById(99L);
    }

    @Test
    void getEquipmentByFarmId_whenFarmExists_shouldReturnEquipmentList() {
        when(farmRepository.existsById(1L)).thenReturn(true);
        when(equipmentRepository.findByFarmId(1L)).thenReturn(List.of(sampleEquipment));

        List<Equipment> result = equipmentService.getEquipmentByFarmId(1L);

        assertEquals(1, result.size());
        assertEquals("EQ-PUMP-001", result.get(0).getEquipmentCode());
        verify(farmRepository).existsById(1L);
        verify(equipmentRepository).findByFarmId(1L);
    }

    @Test
    void getEquipmentByFarmId_whenFarmDoesNotExist_shouldThrowResourceNotFoundException() {
        when(farmRepository.existsById(99L)).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> equipmentService.getEquipmentByFarmId(99L)
        );

        assertEquals("Farm not found with id: 99", exception.getMessage());
        verify(farmRepository).existsById(99L);
        verify(equipmentRepository, never()).findByFarmId(any(Long.class));
    }

    @Test
    void updateEquipment_whenValid_shouldUpdateFieldsWithoutChangingFarmOrCreatedAt() {
        Equipment updatedDetails = new Equipment(
                "EQ-PUMP-001",
                "North Field Pump Upgraded",
                EquipmentType.IRRIGATION_PUMP,
                "Grundfos",
                "CR 20-3",
                LocalDate.of(2025, 4, 1),
                EquipmentStatus.UNDER_MAINTENANCE,
                new Farm()
        );
        LocalDateTime originalCreatedAt = sampleEquipment.getCreatedAt();

        when(equipmentRepository.findById(10L)).thenReturn(Optional.of(sampleEquipment));
        when(equipmentRepository.save(any(Equipment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Equipment result = equipmentService.updateEquipment(10L, updatedDetails);

        assertEquals(10L, result.getId());
        assertEquals("EQ-PUMP-001", result.getEquipmentCode());
        assertEquals("North Field Pump Upgraded", result.getName());
        assertEquals("CR 20-3", result.getModel());
        assertEquals(EquipmentStatus.UNDER_MAINTENANCE, result.getStatus());
        assertEquals(sampleFarm, result.getFarm());
        assertEquals(originalCreatedAt, result.getCreatedAt());
        verify(equipmentRepository).findById(10L);
        verify(equipmentRepository).save(sampleEquipment);
    }

    @Test
    void updateEquipment_whenNewCodeAlreadyExists_shouldThrowIllegalArgumentException() {
        Equipment updatedDetails = new Equipment(
                "EQ-EXISTING-999",
                "Renamed Pump",
                EquipmentType.IRRIGATION_PUMP,
                "Grundfos",
                "CR 20-3",
                LocalDate.of(2025, 4, 1),
                EquipmentStatus.ACTIVE,
                sampleFarm
        );

        when(equipmentRepository.findById(10L)).thenReturn(Optional.of(sampleEquipment));
        when(equipmentRepository.existsByEquipmentCode("EQ-EXISTING-999")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> equipmentService.updateEquipment(10L, updatedDetails)
        );

        assertEquals("Equipment code already exists: EQ-EXISTING-999", exception.getMessage());
        verify(equipmentRepository, never()).save(any(Equipment.class));
    }

    @Test
    void deleteEquipment_whenExists_shouldDeleteEquipment() {
        when(equipmentRepository.findById(10L)).thenReturn(Optional.of(sampleEquipment));

        equipmentService.deleteEquipment(10L);

        verify(equipmentRepository).findById(10L);
        verify(equipmentRepository).delete(sampleEquipment);
    }

    @Test
    void deleteEquipment_whenNotFound_shouldThrowResourceNotFoundException() {
        when(equipmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> equipmentService.deleteEquipment(99L)
        );

        verify(equipmentRepository).findById(99L);
        verify(equipmentRepository, never()).delete(any(Equipment.class));
    }

    @Test
    void searchEquipmentByName_shouldReturnMatchingEquipment() {
        when(equipmentRepository.findByNameContainingIgnoreCase("pump")).thenReturn(List.of(sampleEquipment));

        List<Equipment> result = equipmentService.searchEquipmentByName("pump");

        assertEquals(1, result.size());
        assertEquals("North Field Irrigation Pump", result.get(0).getName());
        verify(equipmentRepository).findByNameContainingIgnoreCase("pump");
    }

    @Test
    void getEquipmentByType_shouldReturnMatchingEquipment() {
        when(equipmentRepository.findByType(EquipmentType.IRRIGATION_PUMP)).thenReturn(List.of(sampleEquipment));

        List<Equipment> result = equipmentService.getEquipmentByType(EquipmentType.IRRIGATION_PUMP);

        assertEquals(1, result.size());
        assertEquals(EquipmentType.IRRIGATION_PUMP, result.get(0).getType());
        verify(equipmentRepository).findByType(EquipmentType.IRRIGATION_PUMP);
    }

    @Test
    void getEquipmentByStatus_shouldReturnMatchingEquipment() {
        when(equipmentRepository.findByStatus(EquipmentStatus.ACTIVE)).thenReturn(List.of(sampleEquipment));

        List<Equipment> result = equipmentService.getEquipmentByStatus(EquipmentStatus.ACTIVE);

        assertEquals(1, result.size());
        assertEquals(EquipmentStatus.ACTIVE, result.get(0).getStatus());
        verify(equipmentRepository).findByStatus(EquipmentStatus.ACTIVE);
    }
}
