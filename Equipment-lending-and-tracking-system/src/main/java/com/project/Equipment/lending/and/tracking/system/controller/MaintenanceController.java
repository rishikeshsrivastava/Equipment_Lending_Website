package com.project.Equipment.lending.and.tracking.system.controller;

import com.project.Equipment.lending.and.tracking.system.entity.Equipment;
import com.project.Equipment.lending.and.tracking.system.entity.Maintenance;
import com.project.Equipment.lending.and.tracking.system.repository.EquipmentRepository;
import com.project.Equipment.lending.and.tracking.system.repository.MaintenanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/maintenance")
@CrossOrigin(origins = "*")
public class MaintenanceController {

    @Autowired
    private MaintenanceRepository maintenanceRepo;

    @Autowired
    private EquipmentRepository equipmentRepo;

    @GetMapping
    public List<Maintenance> getAllMaintenance() {
        return maintenanceRepo.findAll();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Maintenance>> getUserMaintenance(@PathVariable Long userId) {
        List<Maintenance> reports = maintenanceRepo.findByReportedBy(userId);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/equipment/{equipmentId}")
    public ResponseEntity<List<Maintenance>> getEquipmentMaintenance(@PathVariable Long equipmentId) {
        List<Maintenance> reports = maintenanceRepo.findByEquipmentId(equipmentId);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Maintenance>> getByStatus(@PathVariable String status) {
        List<Maintenance> reports = maintenanceRepo.findByStatus(status);
        return ResponseEntity.ok(reports);
    }

    @PostMapping
    public ResponseEntity<?> createMaintenanceReport(@RequestBody Map<String, Object> rawData) {
        try {
            System.out.println("=== MAINTENANCE REPORT REQUEST ===");
            System.out.println(rawData);

            Maintenance maintenance = new Maintenance();

            // Handle equipmentId
            Object equipmentIdObj = rawData.get("equipmentId");
            if (equipmentIdObj == null) equipmentIdObj = rawData.get("equipment_id");
            if (equipmentIdObj != null) {
                maintenance.setEquipmentId(Long.parseLong(equipmentIdObj.toString()));
            }

            // Handle reportedBy
            Object reportedByObj = rawData.get("reportedBy");
            if (reportedByObj == null) reportedByObj = rawData.get("reported_by");
            if (reportedByObj != null) {
                maintenance.setReportedBy(Long.parseLong(reportedByObj.toString()));
            }

            // Handle issueDescription
            String issueDesc = (String) rawData.get("issueDescription");
            if (issueDesc == null) issueDesc = (String) rawData.get("issue_description");
            maintenance.setIssueDescription(issueDesc);

            // Handle reportDate
            String reportDateStr = (String) rawData.get("reportDate");
            if (reportDateStr == null) reportDateStr = (String) rawData.get("report_date");
            if (reportDateStr != null) {
                maintenance.setReportDate(LocalDate.parse(reportDateStr));
            } else {
                maintenance.setReportDate(LocalDate.now());
            }

            // Validate
            if (maintenance.getEquipmentId() == null) {
                return ResponseEntity.badRequest().body("Equipment ID is required");
            }
            if (maintenance.getReportedBy() == null) {
                return ResponseEntity.badRequest().body("Reported by (user ID) is required");
            }
            if (maintenance.getIssueDescription() == null || maintenance.getIssueDescription().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Issue description is required");
            }

            // Check if equipment exists
            Optional<Equipment> equipmentOpt = equipmentRepo.findById(maintenance.getEquipmentId());
            if (!equipmentOpt.isPresent()) {
                return ResponseEntity.badRequest().body("Equipment not found");
            }

            // Update equipment maintenance count
            Equipment equipment = equipmentOpt.get();
            equipment.setMaintenance(equipment.getMaintenance() + 1);
            equipment.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
            equipmentRepo.save(equipment);

            Maintenance saved = maintenanceRepo.save(maintenance);
            System.out.println("✅ Maintenance report saved with ID: " + saved.getId());

            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            System.err.println("❌ Error creating maintenance report: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/resolve")
    public ResponseEntity<?> resolveMaintenance(
            @PathVariable Long id,
            @RequestParam(required = false) String notes) {
        try {
            Maintenance maintenance = maintenanceRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Maintenance report not found"));

            maintenance.setStatus("resolved");
            maintenance.setResolvedDate(LocalDate.now());
            if (notes != null && !notes.trim().isEmpty()) {
                maintenance.setResolutionNotes(notes);
            }

            // Decrease equipment maintenance count
            Optional<Equipment> equipmentOpt = equipmentRepo.findById(maintenance.getEquipmentId());
            if (equipmentOpt.isPresent()) {
                Equipment equipment = equipmentOpt.get();
                if (equipment.getMaintenance() > 0) {
                    equipment.setMaintenance(equipment.getMaintenance() - 1);
                    equipment.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
                    equipmentRepo.save(equipment);
                }
            }

            maintenanceRepo.save(maintenance);
            return ResponseEntity.ok(maintenance);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        try {
            Maintenance maintenance = maintenanceRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Maintenance report not found"));

            maintenance.setStatus(status);
            if ("resolved".equals(status) && maintenance.getResolvedDate() == null) {
                maintenance.setResolvedDate(LocalDate.now());
            }

            maintenanceRepo.save(maintenance);
            return ResponseEntity.ok(maintenance);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}