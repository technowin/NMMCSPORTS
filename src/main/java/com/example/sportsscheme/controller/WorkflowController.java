package com.example.sportsscheme.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.sportsscheme.config.LoginRequired;

@Controller
public class WorkflowController {
    @LoginRequired
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        return "forward:/Workflow/dashboard.html";
    }
}