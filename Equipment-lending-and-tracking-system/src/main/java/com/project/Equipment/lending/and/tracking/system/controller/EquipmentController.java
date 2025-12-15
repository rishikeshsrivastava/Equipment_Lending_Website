package com.project.Equipment.lending.and.tracking.system.controller;

import com.project.Equipment.lending.and.tracking.system.entity.Equipment;
import com.project.Equipment.lending.and.tracking.system.repository.EquipmentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
@CrossOrigin(origins = "*")
public class EquipmentController {

    @Autowired
    private EquipmentRepository equipmentRepo;

    // GET ALL
    @GetMapping
    public ResponseEntity<List<Equipment>> getAll() {
        try {
            List<Equipment> equipment = equipmentRepo.findAll();
            System.out.println("✅ Equipment fetched: " + equipment.size() + " items");
            return ResponseEntity.ok(equipment);
        } catch (Exception e) {
            System.err.println("❌ Error fetching equipment: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    // GET BY ID
    @GetMapping("/{id}")
    public Equipment getById(@PathVariable Long id) {
        return equipmentRepo.findById(id).orElse(null);
    }

    // CREATE
    @PostMapping
    public Equipment create(@RequestBody Equipment equipment) {
        return equipmentRepo.save(equipment);
    }

    // UPDATE
    @PutMapping("/{id}")
    public Equipment update(@PathVariable Long id, @RequestBody Equipment newData) {

        Equipment eq = equipmentRepo.findById(id).orElseThrow();

        eq.setName(newData.getName());
        eq.setCategory(newData.getCategory());
        eq.setTotalQuantity(newData.getTotalQuantity());
        eq.setAvailableQuantity(newData.getAvailableQuantity());
        eq.setMaintenance(newData.getMaintenance());
        eq.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));

        return equipmentRepo.save(eq);
    }


    // DELETE
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        equipmentRepo.deleteById(id);
    }
}

