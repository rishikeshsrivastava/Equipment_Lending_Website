package com.project.Equipment.lending.and.tracking.system.controller;

import com.project.Equipment.lending.and.tracking.system.entity.Accounts;
import com.project.Equipment.lending.and.tracking.system.repository.AccountsRepository;

import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LoginRestController {

    private final AccountsRepository accountsRepository;

    public LoginRestController(AccountsRepository accountsRepository) {
        this.accountsRepository = accountsRepository;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> payload, HttpSession session) {

        Map<String, Object> response = new HashMap<>();
        String username = payload.get("username");
        String password = payload.get("password");

        Accounts user = accountsRepository.findByUsername(username).orElse(null);

        if (user == null || !BCrypt.checkpw(password, user.getPassword())) {
            response.put("success", false);
            response.put("message", "Invalid username or password");
            return response;
        }

        // Store session data
        session.setAttribute("userId", user.getId());
        session.setAttribute("username", user.getUsername());
        session.setAttribute("roleId", user.getRoleId());
        session.setAttribute("role", "user");

        response.put("success", true);
        response.put("userId", user.getId());

        return response;
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        session.invalidate();
        Map<String, Object> res = new HashMap<>();
        res.put("success", true);
        return res;
    }
}
