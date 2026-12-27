package com.agripulse.farmasset.controller;

import com.agripulse.farmasset.dto.EquipmentRequest;
import com.agripulse.farmasset.dto.EquipmentResponse;
import com.agripulse.farmasset.entity.EquipmentStatus;
import com.agripulse.farmasset.entity.EquipmentType;
import com.agripulse.farmasset.service.EquipmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @PostMapping("/farms/{farmId}")
    public ResponseEntity<EquipmentResponse> createEquipment(
            @PathVariable Long farmId,
            @Valid @RequestBody EquipmentRequest request) {
        EquipmentResponse createdEquipment = equipmentService.createEquipment(farmId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEquipment);
    }

    @GetMapping
    public ResponseEntity<List<EquipmentResponse>> getAllEquipment() {
        return ResponseEntity.ok(equipmentService.getAllEquipment());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipmentResponse> getEquipmentById(@PathVariable Long id) {
        return ResponseEntity.ok(equipmentService.getEquipmentById(id));
    }

    @GetMapping("/farms/{farmId}")
    public ResponseEntity<List<EquipmentResponse>> getEquipmentByFarmId(@PathVariable Long farmId) {
        return ResponseEntity.ok(equipmentService.getEquipmentByFarmId(farmId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipmentResponse> updateEquipment(
            @PathVariable Long id,
            @Valid @RequestBody EquipmentRequest request) {
        return ResponseEntity.ok(equipmentService.updateEquipment(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEquipment(@PathVariable Long id) {
        equipmentService.deleteEquipment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<EquipmentResponse>> searchEquipmentByName(@RequestParam String name) {
        return ResponseEntity.ok(equipmentService.searchEquipmentByName(name));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<EquipmentResponse>> getEquipmentByType(@PathVariable EquipmentType type) {
        return ResponseEntity.ok(equipmentService.getEquipmentByType(type));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<EquipmentResponse>> getEquipmentByStatus(@PathVariable EquipmentStatus status) {
        return ResponseEntity.ok(equipmentService.getEquipmentByStatus(status));
    }
}
