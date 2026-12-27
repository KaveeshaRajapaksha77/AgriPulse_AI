package com.agripulse.farmasset.service;

import com.agripulse.farmasset.dto.FarmRequest;
import com.agripulse.farmasset.dto.FarmResponse;
import com.agripulse.farmasset.entity.Farm;
import com.agripulse.farmasset.exception.ResourceNotFoundException;
import com.agripulse.farmasset.mapper.FarmMapper;
import com.agripulse.farmasset.repository.FarmRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FarmService {

    private final FarmRepository farmRepository;
    private final FarmMapper farmMapper;

    public FarmService(FarmRepository farmRepository, FarmMapper farmMapper) {
        this.farmRepository = farmRepository;
        this.farmMapper = farmMapper;
    }

    @Transactional
    public FarmResponse createFarm(FarmRequest request) {
        Farm farm = farmMapper.toEntity(request);
        Farm savedFarm = farmRepository.save(farm);
        return farmMapper.toResponse(savedFarm);
    }

    @Transactional(readOnly = true)
    public List<FarmResponse> getAllFarms() {
        return farmRepository.findAll().stream()
                .map(farmMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FarmResponse getFarmById(Long id) {
        Farm farm = findFarmEntityById(id);
        return farmMapper.toResponse(farm);
    }

    @Transactional
    public FarmResponse updateFarm(Long id, FarmRequest request) {
        Farm existingFarm = findFarmEntityById(id);
        farmMapper.updateEntity(request, existingFarm);
        Farm updatedFarm = farmRepository.saveAndFlush(existingFarm);
        return farmMapper.toResponse(updatedFarm);
    }

    @Transactional
    public void deleteFarm(Long id) {
        Farm existingFarm = findFarmEntityById(id);
        farmRepository.delete(existingFarm);
    }

    @Transactional(readOnly = true)
    public List<FarmResponse> searchFarmsByName(String name) {
        return farmRepository.findByNameContainingIgnoreCase(name).stream()
                .map(farmMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FarmResponse> searchFarmsByLocation(String location) {
        return farmRepository.findByLocationContainingIgnoreCase(location).stream()
                .map(farmMapper::toResponse)
                .toList();
    }

    private Farm findFarmEntityById(Long id) {
        return farmRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farm not found with id: " + id));
    }
}
