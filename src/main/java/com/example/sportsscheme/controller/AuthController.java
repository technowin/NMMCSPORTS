package com.example.sportsscheme.controller;

import com.example.sportsscheme.entity.User;
import com.example.sportsscheme.repository.UserRepository;
import com.example.sportsscheme.service.AuthService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> register(
            @RequestParam("username") String username,
            @RequestParam("firstName") String firstName,
            @RequestParam(value = "middleName", required = false) String middleName,
            @RequestParam("lastName") String lastName,
            @RequestParam("fullName") String fullName,
            @RequestParam("benefecieryName") String benefecieryName,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("aadhar") String aadhar,
            @RequestParam("password") String password,
            @RequestParam("roleId") Long roleId,
            @RequestParam("photo") MultipartFile photo,
            @RequestParam("signature") MultipartFile signature) {

        Map<String, Object> response = new HashMap<>();
        try {
            validateImage(photo, "Photo");
            validateImage(signature, "Signature");

            User user = authService.register(
                    username, email, password, fullName, firstName, middleName,
                    lastName, phone, aadhar, benefecieryName, roleId, photo, signature);

            response.put("success", true);
            response.put("message", "User registered");
            response.put("userId", user.getId());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    private void validateImage(MultipartFile file, String fieldName) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException(fieldName + " file is required.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !(contentType.equalsIgnoreCase("image/jpeg")
                || contentType.equalsIgnoreCase("image/jpg")
                || contentType.equalsIgnoreCase("image/png"))) {
            throw new RuntimeException(fieldName + ": Only JPG, JPEG, PNG allowed.");
        }
        if (file.getSize() > 5L * 1024 * 1024) {
            throw new RuntimeException(fieldName + ": Max size 5MB allowed.");
        }
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body,
                                    jakarta.servlet.http.HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = authService.login(body.get("username"), body.get("password"));

            // Store session attributes
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("fullName", user.getFullName());
            session.setAttribute("roleId", user.getRoleId());

            response.put("success", true);
            response.put("message", "Login successful");
            response.put("userId", user.getId());
            response.put("username", user.getUsername());
            response.put("fullName", user.getFullName());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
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