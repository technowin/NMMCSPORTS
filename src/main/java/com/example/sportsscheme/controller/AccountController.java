package com.example.sportsscheme.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccountController {

    @GetMapping("/login")
    public String login() {
        try {
            return "redirect:/Account/login.html";
        } catch (Exception e) {
            // log the error (optional)
            return "redirect:/error";
        }
    }

    @GetMapping("/register")
    public String register() {
        try {
            return "redirect:/Account/register.html";
        } catch (Exception e) {
            return "redirect:/error";
        }
    }
}