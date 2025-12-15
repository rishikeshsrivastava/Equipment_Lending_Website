package com.project.Equipment.lending.and.tracking.system.controller;

import com.project.Equipment.lending.and.tracking.system.entity.Equipment;
import com.project.Equipment.lending.and.tracking.system.entity.Reservation;
import com.project.Equipment.lending.and.tracking.system.repository.EquipmentRepository;
import com.project.Equipment.lending.and.tracking.system.repository.ReservationRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "*")
public class ReservationController {
    
    @Autowired
    private EquipmentRepository equipmentRepository;
    
    @Autowired
    private ReservationRepository reservationRepo;
    
    @GetMapping
    public List<Reservation> getAllReservations() {
        return reservationRepo.findAll();
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Reservation>> getUserReservations(
            @PathVariable("userId") Long userId) {
        try {
            System.out.println("Fetching reservations for user ID: " + userId);
            List<Reservation> reservations = reservationRepo.findByUserId(userId);
            System.out.println("Found " + reservations.size() + " reservations");
            return ResponseEntity.ok(reservations);
        } catch (Exception e) {
            System.err.println("❌ Error fetching reservations for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createReservation(@RequestBody Map<String, Object> rawData) {
        try {
            System.out.println("=== RESERVATION REQUEST ===");
            System.out.println(rawData);

            Reservation reservation = new Reservation();

            // Handle userId
            Object userIdObj = rawData.get("userId");
            if (userIdObj == null) userIdObj = rawData.get("user_id");

            if (userIdObj != null) {
                if (userIdObj instanceof Integer) {
                    reservation.setUserId(((Integer) userIdObj).longValue());
                } else if (userIdObj instanceof Long) {
                    reservation.setUserId((Long) userIdObj);
                } else {
                    reservation.setUserId(Long.parseLong(userIdObj.toString()));
                }
            }

            // Handle equipmentId
            Object equipmentIdObj = rawData.get("equipmentId");
            if (equipmentIdObj == null) equipmentIdObj = rawData.get("equipment_id");

            if (equipmentIdObj != null) {
                if (equipmentIdObj instanceof Integer) {
                    reservation.setEquipmentId(((Integer) equipmentIdObj).longValue());
                } else if (equipmentIdObj instanceof Long) {
                    reservation.setEquipmentId((Long) equipmentIdObj);
                } else {
                    reservation.setEquipmentId(Long.parseLong(equipmentIdObj.toString()));
                }
            }

            // Handle reservation date
            String reservationDateStr = (String) (rawData.get("reservationDate") != null ?
                rawData.get("reservationDate") : rawData.get("reservation_date"));

            if (reservationDateStr != null) {
                reservation.setReservationDate(LocalDate.parse(reservationDateStr));
            }

            // Handle duration
            Object durationObj = rawData.get("duration");
            if (durationObj != null) {
                if (durationObj instanceof Integer) {
                    reservation.setDuration((Integer) durationObj);
                } else {
                    reservation.setDuration(Integer.parseInt(durationObj.toString()));
                }
            }

            // Validate
            if (reservation.getUserId() == null) {
                return ResponseEntity.badRequest().body("User ID is required");
            }
            if (reservation.getEquipmentId() == null) {
                return ResponseEntity.badRequest().body("Equipment ID is required");
            }
            if (reservation.getReservationDate() == null) {
                return ResponseEntity.badRequest().body("Reservation date is required");
            }

            // Check equipment availability and decrease quantity
            Optional<Equipment> equipmentOpt = equipmentRepository.findById(reservation.getEquipmentId());
            if (!equipmentOpt.isPresent()) {
                System.err.println("❌ Equipment not found with ID: " + reservation.getEquipmentId());
                return ResponseEntity.badRequest().body("Equipment not found");
            }
            
            Equipment equipment = equipmentOpt.get();
            System.out.println("📦 Equipment found: " + equipment.getName() + " - Available: " + equipment.getAvailableQuantity());
            
            if (equipment.getAvailableQuantity() <= 0) {
                System.err.println("❌ Equipment not available. Current quantity: " + equipment.getAvailableQuantity());
                return ResponseEntity.badRequest().body("Equipment not available");
            }
            
            Reservation savedReservation = reservationRepo.save(reservation);
            System.out.println("✅ Reservation saved with ID: " + savedReservation.getId());

            return ResponseEntity.ok(savedReservation);

        } catch (Exception e) {
            System.err.println("❌ Error creating reservation: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelReservation(@PathVariable("id") Long id) {
        try {
            Reservation reservation = reservationRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));

            // Only process cancellation if status is 'pending'
            if (!"pending".equals(reservation.getStatus())) {
                return ResponseEntity.badRequest().body("Only pending reservations can be cancelled");
            }

            reservation.setStatus("cancelled");
            reservationRepo.save(reservation);

            return ResponseEntity.ok(reservation);
        } catch (Exception e) {
            System.err.println("❌ Error cancelling reservation: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}