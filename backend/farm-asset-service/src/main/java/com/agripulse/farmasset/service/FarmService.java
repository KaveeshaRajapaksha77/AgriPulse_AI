package com.agripulse.farmasset.service;

import com.agripulse.farmasset.entity.Farm;
import com.agripulse.farmasset.exception.ResourceNotFoundException;
import com.agripulse.farmasset.repository.FarmRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FarmService {

    private final FarmRepository farmRepository;

    public FarmService(FarmRepository farmRepository) {
        this.farmRepository = farmRepository;
    }

    @Transactional
    public Farm createFarm(Farm farm) {
        return farmRepository.save(farm);
    }

    @Transactional(readOnly = true)
    public List<Farm> getAllFarms() {
        return farmRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Farm getFarmById(Long id) {
        return farmRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farm not found with id: " + id));
    }

    @Transactional
    public Farm updateFarm(Long id, Farm updatedFarm) {
        Farm existingFarm = getFarmById(id);
        existingFarm.setName(updatedFarm.getName());
        existingFarm.setLocation(updatedFarm.getLocation());
        existingFarm.setSize(updatedFarm.getSize());
        existingFarm.setSizeUnit(updatedFarm.getSizeUnit());
        existingFarm.setDescription(updatedFarm.getDescription());
        return farmRepository.save(existingFarm);
    }

    @Transactional
    public void deleteFarm(Long id) {
        Farm existingFarm = getFarmById(id);
        farmRepository.delete(existingFarm);
    }

    @Transactional(readOnly = true)
    public List<Farm> searchFarmsByName(String name) {
        return farmRepository.findByNameContainingIgnoreCase(name);
    }

    @Transactional(readOnly = true)
    public List<Farm> searchFarmsByLocation(String location) {
        return farmRepository.findByLocationContainingIgnoreCase(location);
    }
}
