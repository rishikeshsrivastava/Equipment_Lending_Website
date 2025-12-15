package com.project.Equipment.lending.and.tracking.system.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name = "loans")
public class Loan {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @JsonProperty("user_id")
    @Column(name = "user_id")
    private Long userId;
    
    @JsonProperty("equipment_id")
    @Column(name = "equipment_id")
    private Long equipmentId;
    
    @JsonProperty("checkout_date")
    @Column(name = "checkout_date")
    private LocalDate checkoutDate;
    
    @JsonProperty("due_date")
    @Column(name = "due_date")
    private LocalDate dueDate;
    
    @JsonProperty("return_date")
    @Column(name = "return_date")
    private LocalDate returnDate;
    
    @JsonProperty("status")
    @Column(name = "status")
    private String status;
    
    @JsonProperty("condition_on_return")
    @Column(name = "condition_on_return")
    private String conditionOnReturn;
    
    // Constructors
    public Loan() {}
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public Long getEquipmentId() { return equipmentId; }
    public void setEquipmentId(Long equipmentId) { this.equipmentId = equipmentId; }
    
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public void setCheckoutDate(LocalDate checkoutDate) { this.checkoutDate = checkoutDate; }
    
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getConditionOnReturn() { return conditionOnReturn; }
    public void setConditionOnReturn(String conditionOnReturn) { 
        this.conditionOnReturn = conditionOnReturn; 
    }
    
    @Override
    public String toString() {
        return "Loan{id=" + id + ", userId=" + userId + ", equipmentId=" + equipmentId + 
               ", checkoutDate=" + checkoutDate + ", dueDate=" + dueDate + ", status=" + status + "}";
    }
}