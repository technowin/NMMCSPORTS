package com.example.sportsscheme.service;

import com.example.sportsscheme.entity.PasswordStorage;
import com.example.sportsscheme.entity.User;
import com.example.sportsscheme.repository.PasswordStorageRepository;
import com.example.sportsscheme.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordStorageRepository passwordStorageRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       PasswordStorageRepository passwordStorageRepository) {
        this.userRepository = userRepository;
        this.passwordStorageRepository = passwordStorageRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Transactional
    public User register(String username, String email, String rawPassword,
                         String fullName, String firstName, String middleName,
                         String lastName, String phone, String aadhar,
                         String benefecieryName, Long roleId) {

        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(fullName);
        user.setFirstName(firstName);
        user.setMiddleName(middleName);
        user.setLastName(lastName);
        user.setPhone(phone);
        user.setAadhar(aadhar);
        user.setBenefecieryName(benefecieryName);
        user.setRoleId(roleId != null ? roleId : 2L);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setIsActive(true);
        user.setIsStaff(false);
        user.setIsSuperuser(false);
        user.setEmailVerified(false);
        user.setIsLoggedIn(false);
        user.setFirstTimeLogin(1);
        user.setLastLogin(LocalDateTime.now());
        user.setLastActivity(LocalDateTime.now());

        User saved = userRepository.save(user);

        // TEMPORARY: plain-text storage for development only
        PasswordStorage ps = new PasswordStorage();
        ps.setUserId(saved.getId());
        ps.setPasswordText(rawPassword);
        passwordStorageRepository.save(ps);

        return saved;
    }

    public User login(String username, String rawPassword) {
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if (optionalUser.isEmpty()) {
            throw new RuntimeException("Invalid username or password");
        }
        User user = optionalUser.get();
        if (!user.getIsActive()) {
            throw new RuntimeException("Account is inactive");
        }
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }
        user.setLastLogin(LocalDateTime.now());
        user.setLastActivity(LocalDateTime.now());
        user.setIsLoggedIn(true);
        userRepository.save(user);
        return user;
    }
}