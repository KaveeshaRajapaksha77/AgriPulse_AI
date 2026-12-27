package com.agripulse.farmasset.service;

import com.agripulse.farmasset.dto.EquipmentRequest;
import com.agripulse.farmasset.dto.EquipmentResponse;
import com.agripulse.farmasset.entity.Equipment;
import com.agripulse.farmasset.entity.EquipmentStatus;
import com.agripulse.farmasset.entity.EquipmentType;
import com.agripulse.farmasset.entity.Farm;
import com.agripulse.farmasset.entity.FarmSizeUnit;
import com.agripulse.farmasset.exception.ResourceNotFoundException;
import com.agripulse.farmasset.mapper.EquipmentMapper;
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
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipmentServiceTest {

    @Mock
    private EquipmentRepository equipmentRepository;

    @Mock
    private FarmRepository farmRepository;

    @Mock
    private EquipmentMapper equipmentMapper;

    @InjectMocks
    private EquipmentService equipmentService;

    private Farm sampleFarm;
    private Equipment sampleEquipment;
    private EquipmentRequest sampleRequest;
    private EquipmentResponse sampleResponse;

    @BeforeEach
    void setUp() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 18, 9, 0);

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
        sampleEquipment.setCreatedAt(now);
        sampleEquipment.setUpdatedAt(now);

        sampleRequest = new EquipmentRequest(
                "EQ-PUMP-001",
                "North Field Irrigation Pump",
                EquipmentType.IRRIGATION_PUMP,
                "Grundfos",
                "CR 15-3",
                LocalDate.of(2025, 3, 15),
                EquipmentStatus.ACTIVE
        );

        sampleResponse = new EquipmentResponse(
                10L,
                "EQ-PUMP-001",
                "North Field Irrigation Pump",
                EquipmentType.IRRIGATION_PUMP,
                "Grundfos",
                "CR 15-3",
                LocalDate.of(2025, 3, 15),
                EquipmentStatus.ACTIVE,
                1L,
                "Green Valley Farm",
                now,
                now
        );
    }

    @Test
    void createEquipment_whenFarmExists_shouldSaveAndReturnEquipmentResponse() {
        when(farmRepository.findById(1L)).thenReturn(Optional.of(sampleFarm));
        when(equipmentRepository.existsByEquipmentCode("EQ-PUMP-001")).thenReturn(false);
        when(equipmentMapper.toEntity(sampleRequest)).thenReturn(sampleEquipment);
        when(equipmentRepository.save(sampleEquipment)).thenReturn(sampleEquipment);
        when(equipmentMapper.toResponse(sampleEquipment)).thenReturn(sampleResponse);

        EquipmentResponse result = equipmentService.createEquipment(1L, sampleRequest);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("EQ-PUMP-001", result.getEquipmentCode());
        assertEquals(1L, result.getFarmId());
        assertEquals("Green Valley Farm", result.getFarmName());
        verify(farmRepository).findById(1L);
        verify(equipmentRepository).existsByEquipmentCode("EQ-PUMP-001");
        verify(equipmentMapper).toEntity(sampleRequest);
        verify(equipmentRepository).save(sampleEquipment);
        verify(equipmentMapper).toResponse(sampleEquipment);
    }

    @Test
    void createEquipment_whenFarmDoesNotExist_shouldThrowResourceNotFoundException() {
        when(farmRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> equipmentService.createEquipment(99L, sampleRequest)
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
                () -> equipmentService.createEquipment(1L, sampleRequest)
        );

        assertEquals("Equipment code already exists: EQ-PUMP-001", exception.getMessage());
        verify(equipmentRepository, never()).save(any(Equipment.class));
    }

    @Test
    void getAllEquipment_shouldReturnListOfEquipmentResponses() {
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
        tractor.setId(11L);
        EquipmentResponse tractorResponse = new EquipmentResponse(
                11L, "EQ-TRAC-002", "Utility Tractor", EquipmentType.TRACTOR,
                "John Deere", "5050D", LocalDate.of(2024, 7, 1), EquipmentStatus.ACTIVE,
                1L, "Green Valley Farm", null, null
        );

        when(equipmentRepository.findAll()).thenReturn(List.of(sampleEquipment, tractor));
        when(equipmentMapper.toResponse(sampleEquipment)).thenReturn(sampleResponse);
        when(equipmentMapper.toResponse(tractor)).thenReturn(tractorResponse);

        List<EquipmentResponse> result = equipmentService.getAllEquipment();

        assertEquals(2, result.size());
        assertEquals("EQ-PUMP-001", result.get(0).getEquipmentCode());
        assertEquals("EQ-TRAC-002", result.get(1).getEquipmentCode());
        verify(equipmentRepository).findAll();
    }

    @Test
    void getEquipmentById_whenExists_shouldReturnEquipmentResponse() {
        when(equipmentRepository.findById(10L)).thenReturn(Optional.of(sampleEquipment));
        when(equipmentMapper.toResponse(sampleEquipment)).thenReturn(sampleResponse);

        EquipmentResponse result = equipmentService.getEquipmentById(10L);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("North Field Irrigation Pump", result.getName());
        verify(equipmentRepository).findById(10L);
        verify(equipmentMapper).toResponse(sampleEquipment);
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
    void getEquipmentByFarmId_whenFarmExists_shouldReturnEquipmentResponseList() {
        when(farmRepository.existsById(1L)).thenReturn(true);
        when(equipmentRepository.findByFarmId(1L)).thenReturn(List.of(sampleEquipment));
        when(equipmentMapper.toResponse(sampleEquipment)).thenReturn(sampleResponse);

        List<EquipmentResponse> result = equipmentService.getEquipmentByFarmId(1L);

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
    void updateEquipment_whenValid_shouldUpdateFieldsAndPreserveFarmAndCreatedAt() {
        EquipmentRequest updateRequest = new EquipmentRequest(
                "EQ-PUMP-001",
                "North Field Pump Upgraded",
                EquipmentType.IRRIGATION_PUMP,
                "Grundfos",
                "CR 20-3",
                LocalDate.of(2025, 4, 1),
                EquipmentStatus.UNDER_MAINTENANCE
        );
        LocalDateTime originalCreatedAt = sampleEquipment.getCreatedAt();
        EquipmentResponse updatedResponse = new EquipmentResponse(
                10L, "EQ-PUMP-001", "North Field Pump Upgraded", EquipmentType.IRRIGATION_PUMP,
                "Grundfos", "CR 20-3", LocalDate.of(2025, 4, 1), EquipmentStatus.UNDER_MAINTENANCE,
                1L, "Green Valley Farm", originalCreatedAt, originalCreatedAt
        );

        when(equipmentRepository.findById(10L)).thenReturn(Optional.of(sampleEquipment));
        doAnswer(invocation -> {
            EquipmentRequest req = invocation.getArgument(0);
            Equipment target = invocation.getArgument(1);
            target.setEquipmentCode(req.getEquipmentCode());
            target.setName(req.getName());
            target.setType(req.getType());
            target.setManufacturer(req.getManufacturer());
            target.setModel(req.getModel());
            target.setInstallationDate(req.getInstallationDate());
            target.setStatus(req.getStatus());
            return null;
        }).when(equipmentMapper).updateEntity(updateRequest, sampleEquipment);
        when(equipmentRepository.saveAndFlush(sampleEquipment)).thenReturn(sampleEquipment);
        when(equipmentMapper.toResponse(sampleEquipment)).thenReturn(updatedResponse);

        EquipmentResponse result = equipmentService.updateEquipment(10L, updateRequest);

        assertEquals(10L, result.getId());
        assertEquals("EQ-PUMP-001", result.getEquipmentCode());
        assertEquals("North Field Pump Upgraded", result.getName());
        assertEquals("CR 20-3", result.getModel());
        assertEquals(EquipmentStatus.UNDER_MAINTENANCE, result.getStatus());
        assertEquals(sampleFarm, sampleEquipment.getFarm());
        assertEquals(originalCreatedAt, sampleEquipment.getCreatedAt());
        verify(equipmentRepository).findById(10L);
        verify(equipmentMapper).updateEntity(updateRequest, sampleEquipment);
        verify(equipmentRepository).saveAndFlush(sampleEquipment);
    }

    @Test
    void updateEquipment_whenNewCodeAlreadyExists_shouldThrowIllegalArgumentException() {
        EquipmentRequest updateRequest = new EquipmentRequest(
                "EQ-EXISTING-999",
                "Renamed Pump",
                EquipmentType.IRRIGATION_PUMP,
                "Grundfos",
                "CR 20-3",
                LocalDate.of(2025, 4, 1),
                EquipmentStatus.ACTIVE
        );

        when(equipmentRepository.findById(10L)).thenReturn(Optional.of(sampleEquipment));
        when(equipmentRepository.existsByEquipmentCode("EQ-EXISTING-999")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> equipmentService.updateEquipment(10L, updateRequest)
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
    void searchEquipmentByName_shouldReturnMatchingEquipmentResponses() {
        when(equipmentRepository.findByNameContainingIgnoreCase("pump")).thenReturn(List.of(sampleEquipment));
        when(equipmentMapper.toResponse(sampleEquipment)).thenReturn(sampleResponse);

        List<EquipmentResponse> result = equipmentService.searchEquipmentByName("pump");

        assertEquals(1, result.size());
        assertEquals("North Field Irrigation Pump", result.get(0).getName());
        verify(equipmentRepository).findByNameContainingIgnoreCase("pump");
    }

    @Test
    void getEquipmentByType_shouldReturnMatchingEquipmentResponses() {
        when(equipmentRepository.findByType(EquipmentType.IRRIGATION_PUMP)).thenReturn(List.of(sampleEquipment));
        when(equipmentMapper.toResponse(sampleEquipment)).thenReturn(sampleResponse);

        List<EquipmentResponse> result = equipmentService.getEquipmentByType(EquipmentType.IRRIGATION_PUMP);

        assertEquals(1, result.size());
        assertEquals(EquipmentType.IRRIGATION_PUMP, result.get(0).getType());
        verify(equipmentRepository).findByType(EquipmentType.IRRIGATION_PUMP);
    }

    @Test
    void getEquipmentByStatus_shouldReturnMatchingEquipmentResponses() {
        when(equipmentRepository.findByStatus(EquipmentStatus.ACTIVE)).thenReturn(List.of(sampleEquipment));
        when(equipmentMapper.toResponse(sampleEquipment)).thenReturn(sampleResponse);

        List<EquipmentResponse> result = equipmentService.getEquipmentByStatus(EquipmentStatus.ACTIVE);

        assertEquals(1, result.size());
        assertEquals(EquipmentStatus.ACTIVE, result.get(0).getStatus());
        verify(equipmentRepository).findByStatus(EquipmentStatus.ACTIVE);
    }
}
