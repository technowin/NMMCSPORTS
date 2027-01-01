package com.example.sportsscheme.controller;

import com.example.sportsscheme.entity.User;
import com.example.sportsscheme.repository.DocumentDetailsRepository;
import com.example.sportsscheme.repository.UserRepository;
import com.example.sportsscheme.service.AuthService;
import com.example.sportsscheme.util.CryptoUtil;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final DocumentDetailsRepository documentDetailsRepository;
    private static final String CAPTCHA_CHARS =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public AuthController(AuthService authService, UserRepository userRepository,
                          DocumentDetailsRepository documentDetailsRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.documentDetailsRepository = documentDetailsRepository;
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

            // Aadhaar validation
            String normalizedAadhar = aadhar == null ? "" : aadhar.trim();

            if (!isValidAadhaar(normalizedAadhar)) {
                throw new RuntimeException("Please enter a valid 12-digit Aadhaar number.");
            }

            boolean aadharAlreadyExists = userRepository.findAll().stream()
                    .map(User::getAadharEnc)
                    .filter(enc -> enc != null && !enc.isBlank())
                    .map(CryptoUtil::dec)
                    .anyMatch(plain -> plain.equals(normalizedAadhar));

            if (aadharAlreadyExists) {
                throw new RuntimeException("This Aadhaar number is already registered.");
            }

            // Check duplicate username
            String normalizedUsername = username.trim();

            if (userRepository.existsByUsername(normalizedUsername)) {
                throw new RuntimeException("This username is already registered. Please choose another.");
            }

            validateImage(photo, "Photo");
            validateImage(signature, "Signature");

            User user = authService.register(
                    normalizedUsername, email, password, fullName, firstName, middleName,
                    lastName, phone, normalizedAadhar, benefecieryName, roleId, photo, signature);

            response.put("success", true);
            response.put("message", "User registered");
            response.put("userId", user.getId());
        } catch (Exception e) {
            response.put("success", false);

            String message = e.getMessage();

            if (message != null && message.contains("UK6lisc1l1gp3km53sgs4y8b844")) {
                message = "This Aadhaar number is already registered.";
            }

            response.put("message", message != null
                    ? message
                    : "Registration failed. Please try again.");
        }
        return response;
    }

    private boolean isValidAadhaar(String aadhaar) {
        return aadhaar != null && aadhaar.matches("^[0-9]{12}$");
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

    // ---- SERVER-SIDE CAPTCHA ----
    @GetMapping("/captcha")
    public Map<String, Object> getCaptcha(HttpSession session) {
        String code = generateCaptchaCode();
        session.setAttribute("captcha", code);
        Map<String, Object> response = new HashMap<>();
        response.put("captcha", code);
        return response;
    }

    private String generateCaptchaCode() {
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(CAPTCHA_CHARS.charAt(RANDOM.nextInt(CAPTCHA_CHARS.length())));
        }
        return sb.toString();
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 1. Verify captcha from session
            String sessionCaptcha = (String) session.getAttribute("captcha");
            String inputCaptcha = body.get("captcha");

            if (sessionCaptcha == null || inputCaptcha == null
                    || !sessionCaptcha.equals(inputCaptcha.trim())) {
                response.put("success", false);
                response.put("message", "Invalid captcha. Please try again.");
                return response;
            }

            // Captcha is one-time use
            session.removeAttribute("captcha");

            // 2. Validate credentials
            User user = authService.login(body.get("username"), body.get("password"));

            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("fullName", user.getFullName());
            session.setAttribute("roleId", user.getRoleId().intValue());

            response.put("success", true);
            response.put("message", "Login successful");
            response.put("userId", user.getId());
            response.put("username", user.getUsername());
            response.put("fullName", user.getFullName());
            response.put("roleId", user.getRoleId());            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @GetMapping("/me")
    public Map<String, Object> me(HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        Integer userId = (Integer) session.getAttribute("userId");
        res.put("loggedIn", userId != null);
        res.put("fullName", session.getAttribute("fullName"));
        res.put("username", session.getAttribute("username"));
        res.put("roleId", session.getAttribute("roleId"));
        if (userId != null) {
            documentDetailsRepository
                    .findFirstByUser_IdAndDocumentMaster_DocName(userId, "Applicant Photo")
                    .ifPresent(photo -> res.put("photoPath", photo.getFilepath()));
        }
        return res;
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId != null) {
            // optional: update users.is_logged_in = 0
            userRepository.findById(userId).ifPresent(u -> {
                u.setIsLoggedIn(false);
                u.setLastActivity(java.time.LocalDateTime.now());
                userRepository.save(u);
            });
        }
        session.invalidate();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Logged out successfully");
        return response;
    }

}