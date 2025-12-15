package com.project.Equipment.lending.and.tracking.system.repository;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.Equipment.lending.and.tracking.system.entity.Accounts;

@Repository
public interface AccountsRepository extends JpaRepository<Accounts, Long> {
    Optional<Accounts> findByUsername(String username);
    
    //Accounts findByEmail(String email);
}
