package com.agripulse.farmasset.controller;

import com.agripulse.farmasset.entity.Equipment;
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
    public ResponseEntity<Equipment> createEquipment(
            @PathVariable Long farmId,
            @Valid @RequestBody Equipment equipment) {
        Equipment createdEquipment = equipmentService.createEquipment(farmId, equipment);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEquipment);
    }

    @GetMapping
    public ResponseEntity<List<Equipment>> getAllEquipment() {
        return ResponseEntity.ok(equipmentService.getAllEquipment());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Equipment> getEquipmentById(@PathVariable Long id) {
        return ResponseEntity.ok(equipmentService.getEquipmentById(id));
    }

    @GetMapping("/farms/{farmId}")
    public ResponseEntity<List<Equipment>> getEquipmentByFarmId(@PathVariable Long farmId) {
        return ResponseEntity.ok(equipmentService.getEquipmentByFarmId(farmId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Equipment> updateEquipment(
            @PathVariable Long id,
            @Valid @RequestBody Equipment equipment) {
        return ResponseEntity.ok(equipmentService.updateEquipment(id, equipment));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEquipment(@PathVariable Long id) {
        equipmentService.deleteEquipment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<Equipment>> searchEquipmentByName(@RequestParam String name) {
        return ResponseEntity.ok(equipmentService.searchEquipmentByName(name));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Equipment>> getEquipmentByType(@PathVariable EquipmentType type) {
        return ResponseEntity.ok(equipmentService.getEquipmentByType(type));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Equipment>> getEquipmentByStatus(@PathVariable EquipmentStatus status) {
        return ResponseEntity.ok(equipmentService.getEquipmentByStatus(status));
    }
}
