package com.project.Equipment.lending.and.tracking.system.controller;

import com.project.Equipment.lending.and.tracking.system.entity.Accounts;
import com.project.Equipment.lending.and.tracking.system.repository.AccountsRepository;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class RegistrationController {

    private final AccountsRepository accountsRepository;

    public RegistrationController(AccountsRepository accountsRepository) {
        this.accountsRepository = accountsRepository;
    }

    @PostMapping("/signup")
    @Transactional
    public ResponseEntity<?> register(@RequestBody Accounts user) {

        Optional<Accounts> existing = accountsRepository.findByUsername(user.getUsername());
        if (existing.isPresent()) {
            return ResponseEntity.badRequest().body("Username already taken");
        }

        // Hash password using BCrypt
        String hashedPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt());
        user.setPassword(hashedPassword);

        if (user.getRoleId() == null) {
            user.setRoleId(2);
        }
        user.setCreatedAt(new Timestamp(System.currentTimeMillis()));

        Accounts saved = accountsRepository.save(user);

        return ResponseEntity.ok(saved);
    }
}
