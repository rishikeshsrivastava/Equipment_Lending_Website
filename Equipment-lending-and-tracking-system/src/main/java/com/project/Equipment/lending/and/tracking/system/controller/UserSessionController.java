package com.project.Equipment.lending.and.tracking.system.controller;

import com.project.Equipment.lending.and.tracking.system.entity.Accounts;
import com.project.Equipment.lending.and.tracking.system.repository.AccountsRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class UserSessionController {

    private final AccountsRepository accountsRepository;

    public UserSessionController(AccountsRepository accountsRepository) {
        this.accountsRepository = accountsRepository;
    }

    @GetMapping("/api/user/current")
    public Map<String, Object> getCurrentUser(HttpSession session) {

        Map<String, Object> result = new HashMap<>();

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            // Not logged in → return guest
            result.put("id", null);
            result.put("username", "Guest");
            result.put("role", "guest");
            return result;
        }

        Accounts account = accountsRepository.findById(userId).orElse(null);

        if (account == null) {
            result.put("id", null);
            result.put("username", "Guest");
            result.put("role", "guest");
            return result;
        }

        // Logged-in user → return real data
        result.put("id", account.getId());
        result.put("username", account.getUsername());
        result.put("role", "user");
        result.put("roleId", account.getRoleId());

        return result;
    }
}
