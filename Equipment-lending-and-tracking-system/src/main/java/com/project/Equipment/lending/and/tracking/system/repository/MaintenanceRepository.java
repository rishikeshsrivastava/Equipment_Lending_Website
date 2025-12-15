package com.project.Equipment.lending.and.tracking.system.repository;

import com.project.Equipment.lending.and.tracking.system.entity.Maintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {
    List<Maintenance> findByEquipmentId(Long equipmentId);
    List<Maintenance> findByReportedBy(Long reportedBy);
    List<Maintenance> findByStatus(String status);
    List<Maintenance> findByEquipmentIdAndStatus(Long equipmentId, String status);
}