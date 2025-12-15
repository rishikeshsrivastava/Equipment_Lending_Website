package com.project.Equipment.lending.and.tracking.system.repository;

import com.project.Equipment.lending.and.tracking.system.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);
    List<Reservation> findByEquipmentId(Long equipmentId);
    List<Reservation> findByStatus(String status);
}