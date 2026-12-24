package com.example.sportsscheme.controller;

import jakarta.servlet.http.HttpSession;

import java.util.HashMap;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.Map;

@Controller
public class WorkflowController {

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (userId == null) {
            // not logged in → go to login
            return "redirect:/login";
        }
        // logged in → show dashboard.html
        return "forward:/Account/dashboard.html";
    }

    @GetMapping("/me")
    public Map<String, Object> me(HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        res.put("loggedIn", session.getAttribute("userId") != null);
        res.put("fullName", session.getAttribute("fullName"));
        res.put("username", session.getAttribute("username"));
        return res;
    }
}