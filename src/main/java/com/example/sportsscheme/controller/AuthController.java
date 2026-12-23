package com.example.sportsscheme.controller;

import com.example.sportsscheme.entity.User;
import com.example.sportsscheme.repository.UserRepository;
import com.example.sportsscheme.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(AuthService authService, UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @GetMapping("/check-username")
    public Map<String, Object> checkUsername(@RequestParam String username) {
        Map<String, Object> response = new HashMap<>();
        response.put("exists", userRepository.existsByUsername(username));
        return response;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = authService.register(
                (String) body.get("username"),
                (String) body.get("email"),
                (String) body.get("password"),
                (String) body.get("fullName"),
                (String) body.get("firstName"),
                (String) body.get("middleName"),
                (String) body.get("lastName"),
                (String) body.get("phone"),
                (String) body.get("aadhar"),
                (String) body.get("beneficiaryName"),
                body.get("roleId") != null ? Long.valueOf(body.get("roleId").toString()) : 2L
            );
            response.put("success", true);
            response.put("message", "User registered");
            response.put("userId", user.getId());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = authService.login(body.get("username"), body.get("password"));
            response.put("success", true);
            response.put("message", "Login successful");
            response.put("userId", user.getId());
            response.put("username", user.getUsername());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }
}