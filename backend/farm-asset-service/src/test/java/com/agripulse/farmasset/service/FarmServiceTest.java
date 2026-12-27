package com.agripulse.farmasset.service;

import com.agripulse.farmasset.dto.FarmRequest;
import com.agripulse.farmasset.dto.FarmResponse;
import com.agripulse.farmasset.entity.Farm;
import com.agripulse.farmasset.entity.FarmSizeUnit;
import com.agripulse.farmasset.exception.ResourceNotFoundException;
import com.agripulse.farmasset.mapper.FarmMapper;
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
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FarmServiceTest {

    @Mock
    private FarmRepository farmRepository;

    @Mock
    private FarmMapper farmMapper;

    @InjectMocks
    private FarmService farmService;

    private Farm sampleFarm;
    private FarmRequest sampleRequest;
    private FarmResponse sampleResponse;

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
        sampleFarm.setCreatedAt(now);
        sampleFarm.setUpdatedAt(now);

        sampleRequest = new FarmRequest(
                "Green Valley Farm",
                "Kandy",
                new BigDecimal("25.50"),
                FarmSizeUnit.ACRES,
                "Irrigated vegetable farm"
        );

        sampleResponse = new FarmResponse(
                1L,
                "Green Valley Farm",
                "Kandy",
                new BigDecimal("25.50"),
                FarmSizeUnit.ACRES,
                "Irrigated vegetable farm",
                now,
                now
        );
    }

    @Test
    void createFarm_shouldSaveAndReturnFarmResponse() {
        when(farmMapper.toEntity(sampleRequest)).thenReturn(sampleFarm);
        when(farmRepository.save(sampleFarm)).thenReturn(sampleFarm);
        when(farmMapper.toResponse(sampleFarm)).thenReturn(sampleResponse);

        FarmResponse result = farmService.createFarm(sampleRequest);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Green Valley Farm", result.getName());
        verify(farmMapper).toEntity(sampleRequest);
        verify(farmRepository).save(sampleFarm);
        verify(farmMapper).toResponse(sampleFarm);
    }

    @Test
    void getAllFarms_shouldReturnListOfFarmResponses() {
        Farm secondFarm = new Farm("Sunrise Acres", "Matale", new BigDecimal("12.00"), FarmSizeUnit.HECTARES, null);
        secondFarm.setId(2L);
        FarmResponse secondResponse = new FarmResponse(
                2L, "Sunrise Acres", "Matale", new BigDecimal("12.00"), FarmSizeUnit.HECTARES, null, null, null
        );

        when(farmRepository.findAll()).thenReturn(List.of(sampleFarm, secondFarm));
        when(farmMapper.toResponse(sampleFarm)).thenReturn(sampleResponse);
        when(farmMapper.toResponse(secondFarm)).thenReturn(secondResponse);

        List<FarmResponse> farms = farmService.getAllFarms();

        assertEquals(2, farms.size());
        assertEquals("Green Valley Farm", farms.get(0).getName());
        assertEquals("Sunrise Acres", farms.get(1).getName());
        verify(farmRepository).findAll();
    }

    @Test
    void getFarmById_whenFarmExists_shouldReturnFarmResponse() {
        when(farmRepository.findById(1L)).thenReturn(Optional.of(sampleFarm));
        when(farmMapper.toResponse(sampleFarm)).thenReturn(sampleResponse);

        FarmResponse result = farmService.getFarmById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Kandy", result.getLocation());
        verify(farmRepository).findById(1L);
        verify(farmMapper).toResponse(sampleFarm);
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
    void updateFarm_whenFarmExists_shouldUpdateFieldsAndReturnFarmResponse() {
        FarmRequest updateRequest = new FarmRequest(
                "Green Valley Estate",
                "Nuwara Eliya",
                new BigDecimal("40.00"),
                FarmSizeUnit.HECTARES,
                "Expanded tea and vegetable estate"
        );
        LocalDateTime originalCreatedAt = sampleFarm.getCreatedAt();
        FarmResponse updatedResponse = new FarmResponse(
                1L,
                "Green Valley Estate",
                "Nuwara Eliya",
                new BigDecimal("40.00"),
                FarmSizeUnit.HECTARES,
                "Expanded tea and vegetable estate",
                originalCreatedAt,
                originalCreatedAt
        );

        when(farmRepository.findById(1L)).thenReturn(Optional.of(sampleFarm));
        doAnswer(invocation -> {
            FarmRequest req = invocation.getArgument(0);
            Farm target = invocation.getArgument(1);
            target.setName(req.getName());
            target.setLocation(req.getLocation());
            target.setSize(req.getSize());
            target.setSizeUnit(req.getSizeUnit());
            target.setDescription(req.getDescription());
            return null;
        }).when(farmMapper).updateEntity(updateRequest, sampleFarm);
        when(farmRepository.saveAndFlush(sampleFarm)).thenReturn(sampleFarm);
        when(farmMapper.toResponse(sampleFarm)).thenReturn(updatedResponse);

        FarmResponse result = farmService.updateFarm(1L, updateRequest);

        assertEquals(1L, result.getId());
        assertEquals("Green Valley Estate", result.getName());
        assertEquals("Nuwara Eliya", result.getLocation());
        assertEquals(new BigDecimal("40.00"), result.getSize());
        assertEquals(FarmSizeUnit.HECTARES, result.getSizeUnit());
        assertEquals("Expanded tea and vegetable estate", result.getDescription());
        assertEquals(originalCreatedAt, result.getCreatedAt());
        verify(farmRepository).findById(1L);
        verify(farmMapper).updateEntity(updateRequest, sampleFarm);
        verify(farmRepository).saveAndFlush(sampleFarm);
    }

    @Test
    void updateFarm_whenFarmDoesNotExist_shouldThrowResourceNotFoundException() {
        FarmRequest updateRequest = new FarmRequest(
                "New Name", "Colombo", new BigDecimal("10.00"), FarmSizeUnit.ACRES, null
        );
        when(farmRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> farmService.updateFarm(99L, updateRequest)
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
    void searchFarmsByName_shouldReturnMatchingFarmResponses() {
        when(farmRepository.findByNameContainingIgnoreCase("valley")).thenReturn(List.of(sampleFarm));
        when(farmMapper.toResponse(sampleFarm)).thenReturn(sampleResponse);

        List<FarmResponse> results = farmService.searchFarmsByName("valley");

        assertEquals(1, results.size());
        assertEquals("Green Valley Farm", results.get(0).getName());
        verify(farmRepository).findByNameContainingIgnoreCase("valley");
    }

    @Test
    void searchFarmsByLocation_shouldReturnMatchingFarmResponses() {
        when(farmRepository.findByLocationContainingIgnoreCase("kandy")).thenReturn(List.of(sampleFarm));
        when(farmMapper.toResponse(sampleFarm)).thenReturn(sampleResponse);

        List<FarmResponse> results = farmService.searchFarmsByLocation("kandy");

        assertEquals(1, results.size());
        assertEquals("Kandy", results.get(0).getLocation());
        verify(farmRepository).findByLocationContainingIgnoreCase("kandy");
    }
}
