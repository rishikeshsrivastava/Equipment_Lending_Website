package com.project.Equipment.lending.and.tracking.system.controller;

import com.project.Equipment.lending.and.tracking.system.entity.Equipment;
import com.project.Equipment.lending.and.tracking.system.entity.Loan;
import com.project.Equipment.lending.and.tracking.system.repository.EquipmentRepository;
import com.project.Equipment.lending.and.tracking.system.repository.LoanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loans")
@CrossOrigin(origins = "*")
public class LoanController {
    
    @Autowired
    private LoanRepository loanRepo;
    
    @Autowired
    private EquipmentRepository equipmentRepository;
    
    @GetMapping
    public List<Loan> getAllLoans() {
        return loanRepo.findAll();
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Loan>> getLoansByUserId(@PathVariable("userId") Long userId) {
        try {
            System.out.println("Fetching loans for user ID: " + userId);
            List<Loan> loans = loanRepo.findByUserId(userId);
            System.out.println("Found " + loans.size() + " loans");
            return ResponseEntity.ok(loans);
        } catch (Exception e) {
            System.err.println("❌ Error fetching loans for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createLoan(@RequestBody Map<String, Object> rawData) {
        try {
            System.out.println("=== RAW REQUEST DATA ===");
            System.out.println(rawData);
            System.out.println("========================");
            
            Loan loan = new Loan();
            
            // Handle userId
            Object userIdObj = rawData.get("userId");
            if (userIdObj == null) userIdObj = rawData.get("user_id");
            
            if (userIdObj != null) {
                if (userIdObj instanceof Integer) {
                    loan.setUserId(((Integer) userIdObj).longValue());
                } else if (userIdObj instanceof Long) {
                    loan.setUserId((Long) userIdObj);
                } else {
                    loan.setUserId(Long.parseLong(userIdObj.toString()));
                }
            }
            
            // Handle equipmentId
            Object equipmentIdObj = rawData.get("equipmentId");
            if (equipmentIdObj == null) equipmentIdObj = rawData.get("equipment_id");
            
            if (equipmentIdObj != null) {
                if (equipmentIdObj instanceof Integer) {
                    loan.setEquipmentId(((Integer) equipmentIdObj).longValue());
                } else if (equipmentIdObj instanceof Long) {
                    loan.setEquipmentId((Long) equipmentIdObj);
                } else {
                    loan.setEquipmentId(Long.parseLong(equipmentIdObj.toString()));
                }
            }
            
            // Handle dates
            String checkoutDateStr = (String) (rawData.get("checkoutDate") != null ? 
                rawData.get("checkoutDate") : rawData.get("checkout_date"));
            String dueDateStr = (String) (rawData.get("dueDate") != null ? 
                rawData.get("dueDate") : rawData.get("due_date"));
            String status = (String) rawData.get("status");
            
            if (checkoutDateStr != null) {
                loan.setCheckoutDate(LocalDate.parse(checkoutDateStr));
            } else {
                loan.setCheckoutDate(LocalDate.now());
            }
            
            if (dueDateStr != null) {
                loan.setDueDate(LocalDate.parse(dueDateStr));
            }
            
            if (status != null) {
                loan.setStatus(status);
            } else {
                loan.setStatus("on-loan");
            }
            
            System.out.println("Constructed loan object: " + loan);
            
            if (loan.getUserId() == null) {
                return ResponseEntity.badRequest().body("User ID is required. Received: " + rawData);
            }
            if (loan.getEquipmentId() == null) {
                return ResponseEntity.badRequest().body("Equipment ID is required. Received: " + rawData);
            }
            if (loan.getDueDate() == null) {
                return ResponseEntity.badRequest().body("Due date is required. Received: " + rawData);
            }
            
            Equipment equipment = equipmentRepository.findById(loan.getEquipmentId())
                .orElseThrow(() -> new RuntimeException("Equipment not found with ID: " + loan.getEquipmentId()));
            
            if (equipment.getAvailableQuantity() <= 0) {
                return ResponseEntity.badRequest().body("Equipment not available for checkout");
            }
            
            equipment.setAvailableQuantity(equipment.getAvailableQuantity() - 1);
            equipment.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            equipmentRepository.save(equipment);
            
            Loan savedLoan = loanRepo.save(loan);
            System.out.println("✅ Loan saved successfully with ID: " + savedLoan.getId());
            
            return ResponseEntity.ok(savedLoan);
            
        } catch (Exception e) {
            System.err.println("❌ Error creating loan: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
    
    @PutMapping("/{id}/return")
    public ResponseEntity<?> returnLoan(
            @PathVariable("id") Long id, 
            @RequestParam(value = "condition", required = false) String condition) {
        try {
            System.out.println("Processing return for loan ID: " + id);
            System.out.println("Condition: " + condition);
            
            Loan loan = loanRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Loan not found with ID: " + id));
            
            if (!"on-loan".equalsIgnoreCase(loan.getStatus())) {
                return ResponseEntity.badRequest().body("Loan is not currently checked out.");
            }
            
            loan.setStatus("returned");
            loan.setConditionOnReturn(condition != null ? condition : "No condition notes provided");
            loan.setReturnDate(LocalDate.now());
            
            Loan updatedLoan = loanRepo.save(loan);
            System.out.println("✅ Loan returned successfully");
            
            equipmentRepository.findById(loan.getEquipmentId()).ifPresent(eq -> {
                eq.setAvailableQuantity(eq.getAvailableQuantity() + 1);
                eq.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
                equipmentRepository.save(eq);
            });
            
            return ResponseEntity.ok(updatedLoan);
            
        } catch (Exception e) {
            System.err.println("❌ Error returning loan: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}