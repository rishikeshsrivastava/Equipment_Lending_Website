package com.project.Equipment.lending.and.tracking.system.repository;



import com.project.Equipment.lending.and.tracking.system.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    // FIXED: Changed int to Long
    List<Loan> findByUserId(Long userId);
}