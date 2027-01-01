package com.example.sportsscheme.service;

import com.example.sportsscheme.entity.DocumentDetails;
import com.example.sportsscheme.entity.DocumentMaster;
import com.example.sportsscheme.entity.PasswordStorage;
import com.example.sportsscheme.entity.User;
import com.example.sportsscheme.repository.DocumentDetailsRepository;
import com.example.sportsscheme.repository.DocumentMasterRepository;
import com.example.sportsscheme.repository.PasswordStorageRepository;
import com.example.sportsscheme.repository.UserRepository;
import com.example.sportsscheme.util.CryptoUtil;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordStorageRepository passwordStorageRepository;
    private final DocumentMasterRepository documentMasterRepository;
    private final DocumentDetailsRepository documentDetailsRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${app.upload.base-dir}")
    private String uploadBaseDir;

    public AuthService(UserRepository userRepository,
                       PasswordStorageRepository passwordStorageRepository,
                       DocumentMasterRepository documentMasterRepository,
                       DocumentDetailsRepository documentDetailsRepository) {
        this.userRepository = userRepository;
        this.passwordStorageRepository = passwordStorageRepository;
        this.documentMasterRepository = documentMasterRepository;
        this.documentDetailsRepository = documentDetailsRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Transactional
    public User register(String username, String email, String rawPassword,
                         String fullName, String firstName, String middleName,
                         String lastName, String phone, String aadhar,
                         String benefecieryName, Long roleId,
                         MultipartFile photo, MultipartFile signature) {

        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }
        String plainAadhar = aadhar.trim();

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(fullName);
        user.setFirstName(firstName);
        user.setMiddleName(middleName);
        user.setLastName(lastName);
        user.setPhone(phone);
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
        // user.setAadhar(plainAadhar);
        user.setAadharEnc(CryptoUtil.enc(plainAadhar));

        User saved = userRepository.save(user);

        // TEMPORARY: plain-text storage for development only
        PasswordStorage ps = new PasswordStorage();
        ps.setUserId(saved.getId());
        ps.setPasswordText(rawPassword);
        passwordStorageRepository.save(ps);

        // Save photo + signature files and document_details rows
        saveUserDocument(saved, photo, "Applicant Photo");
        saveUserDocument(saved, signature, "Applicant Signature");

        return saved;
    }

    private void saveUserDocument(User user, MultipartFile file, String docName) {
        try {
            DocumentMaster docMaster = documentMasterRepository.findByDocName(docName)
                    .orElseThrow(() -> new RuntimeException("Document type not found: " + docName));

            Path folder = Paths.get(uploadBaseDir, "NMMCSports", user.getUsername(), docMaster.getDocSubpath());
            Files.createDirectories(folder);

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isBlank()) {
                throw new RuntimeException("Invalid file name for " + docName);
            }

            Path target = folder.resolve(originalFilename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            String relativePath = "NMMCSports/" + user.getUsername() + "/"
                    + docMaster.getDocSubpath() + "/" + originalFilename;

            DocumentDetails details = new DocumentDetails();
            details.setFilename(originalFilename);
            details.setFilepath(relativePath);
            details.setDocumentMaster(docMaster);
            details.setUser(user);
            details.setCreatedAt(LocalDateTime.now());
            details.setCreatedBy(user.getUsername());
            details.setUpdatedAt(LocalDateTime.now());
            details.setUpdatedBy(user.getUsername());
            details.setUsername(user.getUsername());
            details.setYear(null); // registration not tied to a year
            documentDetailsRepository.save(details);

        } catch (IOException e) {
            throw new RuntimeException("Failed to save " + docName + ": " + e.getMessage(), e);
        }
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