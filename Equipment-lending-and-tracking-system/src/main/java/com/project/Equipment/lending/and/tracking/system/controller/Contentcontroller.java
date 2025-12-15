package com.project.Equipment.lending.and.tracking.system.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.HashMap;
import java.util.Map;

@Controller
public class Contentcontroller {

    // -----------------------------
    // DEFAULT PAGE → OPEN LOGIN.HTML
    // -----------------------------
    @GetMapping("/")
    public String root() {
        return "forward:/login.html";
    }

    // -----------------------------
    // LOAD CURRENT USER DATA
    // -----------------------------
    private Map<String, Object> loadCurrentUser(HttpSession session) {
        Map<String, Object> user = new HashMap<>();

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            user.put("id", null);
            user.put("username", "Guest");
            user.put("role", "guest");
        } else {
            user.put("id", userId);
            user.put("username", session.getAttribute("username"));
            user.put("role", "user");
            user.put("roleId", session.getAttribute("roleId"));
        }

        return user;
    }

    @GetMapping("/index")
    public String index(Model model, HttpSession session) {
        model.addAttribute("currentUser", loadCurrentUser(session));
        return "index";
    }

    @GetMapping("/browse")
    public String browse(Model model, HttpSession session) {
        model.addAttribute("currentUser", loadCurrentUser(session));
        return "browse";
    }
}

