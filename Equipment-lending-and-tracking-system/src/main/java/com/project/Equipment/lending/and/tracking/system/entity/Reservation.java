package com.project.Equipment.lending.and.tracking.system.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "reservations")
public class Reservation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "equipment_id")
    private Long equipmentId;
    
    @Column(name = "reservation_date")
    private LocalDate reservationDate;
    
    @Column(name = "duration")
    private Integer duration;
    
    @Column(name = "status")
    private String status; // 'pending', 'approved', 'cancelled', 'completed'
    
    @Column(name = "created_at")
    private LocalDate createdAt;
    
    // Constructors
    public Reservation() {
        this.createdAt = LocalDate.now();
        this.status = "pending";
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public Long getEquipmentId() { return equipmentId; }
    public void setEquipmentId(Long equipmentId) { this.equipmentId = equipmentId; }
    
    public LocalDate getReservationDate() { return reservationDate; }
    public void setReservationDate(LocalDate reservationDate) { 
        this.reservationDate = reservationDate; 
    }
    
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }
    
    @Override
    public String toString() {
        return "Reservation{id=" + id + ", userId=" + userId + 
               ", equipmentId=" + equipmentId + ", reservationDate=" + reservationDate + 
               ", duration=" + duration + ", status=" + status + "}";
    }
}