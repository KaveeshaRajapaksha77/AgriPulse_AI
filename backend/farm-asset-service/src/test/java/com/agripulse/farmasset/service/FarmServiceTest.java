package com.agripulse.farmasset.service;

import com.agripulse.farmasset.entity.Farm;
import com.agripulse.farmasset.entity.FarmSizeUnit;
import com.agripulse.farmasset.exception.ResourceNotFoundException;
import com.agripulse.farmasset.repository.FarmRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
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
class FarmServiceTest {

    @Mock
    private FarmRepository farmRepository;

    @InjectMocks
    private FarmService farmService;

    private Farm sampleFarm;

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
        sampleFarm.setCreatedAt(LocalDateTime.of(2026, 12, 18, 9, 0));
        sampleFarm.setUpdatedAt(LocalDateTime.of(2026, 12, 18, 9, 0));
    }

    @Test
    void createFarm_shouldSaveAndReturnFarm() {
        when(farmRepository.save(sampleFarm)).thenReturn(sampleFarm);

        Farm result = farmService.createFarm(sampleFarm);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Green Valley Farm", result.getName());
        verify(farmRepository).save(sampleFarm);
    }

    @Test
    void getAllFarms_shouldReturnListOfFarms() {
        Farm secondFarm = new Farm("Sunrise Acres", "Matale", new BigDecimal("12.00"), FarmSizeUnit.HECTARES, null);
        when(farmRepository.findAll()).thenReturn(List.of(sampleFarm, secondFarm));

        List<Farm> farms = farmService.getAllFarms();

        assertEquals(2, farms.size());
        assertEquals("Green Valley Farm", farms.get(0).getName());
        assertEquals("Sunrise Acres", farms.get(1).getName());
        verify(farmRepository).findAll();
    }

    @Test
    void getFarmById_whenFarmExists_shouldReturnFarm() {
        when(farmRepository.findById(1L)).thenReturn(Optional.of(sampleFarm));

        Farm result = farmService.getFarmById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Kandy", result.getLocation());
        verify(farmRepository).findById(1L);
    }

    @Test
    void getFarmById_whenFarmDoesNotExist_shouldThrowResourceNotFoundException() {
        when(farmRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> farmService.getFarmById(99L)
        );

        assertEquals("Farm not found with id: 99", exception.getMessage());
        verify(farmRepository).findById(99L);
    }

    @Test
    void updateFarm_whenFarmExists_shouldUpdateFieldsAndSave() {
        Farm updatedDetails = new Farm(
                "Green Valley Estate",
                "Nuwara Eliya",
                new BigDecimal("40.00"),
                FarmSizeUnit.HECTARES,
                "Expanded tea and vegetable estate"
        );
        LocalDateTime originalCreatedAt = sampleFarm.getCreatedAt();

        when(farmRepository.findById(1L)).thenReturn(Optional.of(sampleFarm));
        when(farmRepository.save(any(Farm.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Farm result = farmService.updateFarm(1L, updatedDetails);

        assertEquals(1L, result.getId());
        assertEquals("Green Valley Estate", result.getName());
        assertEquals("Nuwara Eliya", result.getLocation());
        assertEquals(new BigDecimal("40.00"), result.getSize());
        assertEquals(FarmSizeUnit.HECTARES, result.getSizeUnit());
        assertEquals("Expanded tea and vegetable estate", result.getDescription());
        assertEquals(originalCreatedAt, result.getCreatedAt());
        verify(farmRepository).findById(1L);
        verify(farmRepository).save(sampleFarm);
    }

    @Test
    void updateFarm_whenFarmDoesNotExist_shouldThrowResourceNotFoundException() {
        Farm updatedDetails = new Farm("New Name", "Colombo", new BigDecimal("10.00"), FarmSizeUnit.ACRES, null);
        when(farmRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> farmService.updateFarm(99L, updatedDetails)
        );

        verify(farmRepository).findById(99L);
        verify(farmRepository, never()).save(any(Farm.class));
    }

    @Test
    void deleteFarm_whenFarmExists_shouldDeleteFarm() {
        when(farmRepository.findById(1L)).thenReturn(Optional.of(sampleFarm));

        farmService.deleteFarm(1L);

        verify(farmRepository).findById(1L);
        verify(farmRepository).delete(sampleFarm);
    }

    @Test
    void deleteFarm_whenFarmDoesNotExist_shouldThrowResourceNotFoundException() {
        when(farmRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> farmService.deleteFarm(99L)
        );

        verify(farmRepository).findById(99L);
        verify(farmRepository, never()).delete(any(Farm.class));
    }

    @Test
    void searchFarmsByName_shouldReturnMatchingFarms() {
        when(farmRepository.findByNameContainingIgnoreCase("valley")).thenReturn(List.of(sampleFarm));

        List<Farm> results = farmService.searchFarmsByName("valley");

        assertEquals(1, results.size());
        assertEquals("Green Valley Farm", results.get(0).getName());
        verify(farmRepository).findByNameContainingIgnoreCase("valley");
    }

    @Test
    void searchFarmsByLocation_shouldReturnMatchingFarms() {
        when(farmRepository.findByLocationContainingIgnoreCase("kandy")).thenReturn(List.of(sampleFarm));

        List<Farm> results = farmService.searchFarmsByLocation("kandy");

        assertEquals(1, results.size());
        assertEquals("Kandy", results.get(0).getLocation());
        verify(farmRepository).findByLocationContainingIgnoreCase("kandy");
    }
}
