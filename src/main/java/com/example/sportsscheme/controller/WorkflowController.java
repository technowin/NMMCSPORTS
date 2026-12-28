package com.example.sportsscheme.controller;

import com.example.sportsscheme.config.LoginRequired;
import com.example.sportsscheme.entity.*;
import com.example.sportsscheme.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Controller
public class WorkflowController {

    private final ContentMasterRepository contentRepo;
    private final DocumentMasterRepository docMasterRepo;
    private final DocumentDetailsRepository docDetailRepo;
    private final ApplicationFormRepository appFormRepo;
    private final UserRepository userRepo;
    private final ParameterMasterRepository paramRepo;

    @Value("${app.upload.base-dir}")
    private String uploadBaseDir;

    public WorkflowController(ContentMasterRepository contentRepo,
                          DocumentMasterRepository docMasterRepo,
                          DocumentDetailsRepository docDetailRepo,
                          ApplicationFormRepository appFormRepo,
                          UserRepository userRepo,
                          ParameterMasterRepository paramRepo) {
        this.contentRepo = contentRepo;
        this.docMasterRepo = docMasterRepo;
        this.docDetailRepo = docDetailRepo;
        this.appFormRepo = appFormRepo;
        this.userRepo = userRepo;
        this.paramRepo = paramRepo;
    }

    @ResponseBody
    @GetMapping("/api/params")
    public List<ParameterMaster> getParams(@RequestParam String name) {
        return paramRepo.findByParameterNameAndIsActiveOrderByParameterIdAsc(name, 1);
    }

    // -------- PAGE ROUTES --------

    @LoginRequired
    @GetMapping("/dashboard")
    public String dashboard() {
        return "forward:/Workflow/dashboard.html";
    }

    @LoginRequired
    @GetMapping("/application")
    public String applicationPage() {
        return "forward:/Workflow/application.html";
    }

    @LoginRequired
    @GetMapping("/application-form")
    public String applicationFormPage() {
        return "forward:/Workflow/application-form.html";
    }

    // -------- API: Content / Prefill / Submit --------

    @ResponseBody
    @GetMapping("/api/content/applicationform")
    public List<ContentMaster> getInstructions() {
        return contentRepo.findByApplicableFor("applicationform");
    }

    @ResponseBody
    @GetMapping("/api/application/prefill")
    public Map<String, Object> prefill(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        User user = userRepo.findById(userId).orElseThrow();
        Map<String, Object> res = new HashMap<>();
        res.put("firstName", user.getFirstName());
        res.put("middleName", user.getMiddleName());
        res.put("lastName", user.getLastName());
        res.put("fullName", user.getFullName());
        res.put("aadhar", user.getAadhar());
        res.put("mobile", user.getPhone());
        res.put("username", user.getUsername());

        List<DocumentDetails> docs = docDetailRepo.findByUser_Id(userId);
        for (DocumentDetails d : docs) {
            if ("Applicant Photo".equals(d.getDocumentMaster().getDocName())) {
                res.put("photoPath", d.getFilepath());
            }
            if ("Applicant Signature".equals(d.getDocumentMaster().getDocName())) {
                res.put("signaturePath", d.getFilepath());
            }
        }
        return res;
    }

    @ResponseBody
    @PostMapping(value = "/api/application/submit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> submit(@RequestParam Map<String, String> params,
                                      @RequestParam Map<String, MultipartFile> files,
                                      HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        try {
            Integer userId = (Integer) session.getAttribute("userId");
            User user = userRepo.findById(userId).orElseThrow();

            ApplicationForm form = appFormRepo.findByUser_Id(userId).orElse(new ApplicationForm());
            form.setUser(user);
            form.setYear(params.get("year"));
            form.setFirstName(params.get("firstName"));
            form.setMiddleName(params.get("middleName"));
            form.setLastName(params.get("lastName"));
            form.setFullName(params.get("fullName"));
            form.setAadhar(params.get("aadhar"));
            form.setMobile(params.get("mobile"));
            form.setDob(LocalDate.parse(params.get("dob")));
            form.setGender(params.get("gender"));
            form.setAddress(params.get("address"));
            form.setWardNo(params.get("wardNo"));
            form.setWardName(params.get("wardName"));
            form.setYearsInWard(Integer.valueOf(params.get("yearsInWard")));
            form.setAchievementLevel(params.get("achievementLevel"));
            form.setSportType(params.get("sportType"));
            form.setAchievement(params.get("achievement"));
            form.setOrganisingAuthority(params.get("organisingAuthority"));
            form.setAgeGroup(params.get("ageGroup"));
            form.setTrackSuitSize(params.get("trackSuitSize"));
            form.setBankName(params.get("bankName"));
            form.setIfscCode(params.get("ifscCode"));
            form.setAccountName(params.get("accountName"));
            form.setAccountNo(params.get("accountNo"));
            form.setUpdatedAt(LocalDateTime.now());
            if (form.getCreatedAt() == null) form.setCreatedAt(LocalDateTime.now());
            appFormRepo.save(form);

            for (Map.Entry<String, MultipartFile> entry : files.entrySet()) {
                MultipartFile file = entry.getValue();
                if (file != null && !file.isEmpty()) {
                    validatePdf(file);
                    saveOrReplaceDocument(user, file, entry.getKey());
                }
            }

            res.put("success", true);
            res.put("message", "Application submitted successfully");
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    private void validatePdf(MultipartFile file) {
        String ct = file.getContentType();
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (ct == null || !ct.equalsIgnoreCase("application/pdf") || !name.endsWith(".pdf")) {
            throw new RuntimeException("Only PDF files are allowed.");
        }
        if (file.getSize() > 5L * 1024 * 1024) {
            throw new RuntimeException("Max size 5MB allowed.");
        }
    }

    private void saveOrReplaceDocument(User user, MultipartFile file, String fieldName) throws Exception {
        String docMasterName = switch (fieldName) {
            case "aadharCard" -> "Aadhar Card";
            case "bankPassbook" -> "Bank Passbook";
            case "sportsCertificate" -> "Sports Certificate";
            case "selfDeclaration" -> "Self Declaration (signed)";
            default -> fieldName;
        };

        DocumentMaster master = docMasterRepo.findByDocName(docMasterName)
                .orElseThrow(() -> new RuntimeException("Document master not found: " + docMasterName));

        List<DocumentDetails> existing = docDetailRepo.findByUser_Id(user.getId());
        for (DocumentDetails old : existing) {
            if (old.getDocumentMaster().getId().equals(master.getId())) {
                Path oldPath = Paths.get(uploadBaseDir, old.getFilepath());
                Files.deleteIfExists(oldPath);
                docDetailRepo.delete(old);
            }
        }

        Path folder = Paths.get(uploadBaseDir, "NMMCSports", user.getUsername(), master.getDocSubpath());
        Files.createDirectories(folder);
        Path target = folder.resolve(file.getOriginalFilename());
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        DocumentDetails details = new DocumentDetails();
        details.setFilename(file.getOriginalFilename());
        details.setFilepath("NMMCSports/" + user.getUsername() + "/" + master.getDocSubpath() + "/" + file.getOriginalFilename());
        details.setDocumentMaster(master);
        details.setUser(user);
        details.setCreatedAt(LocalDateTime.now());
        details.setCreatedBy(user.getUsername());
        details.setUpdatedAt(LocalDateTime.now());
        details.setUpdatedBy(user.getUsername());
        docDetailRepo.save(details);
    }

    // -------- SERVE FILES --------

    @GetMapping("/api/files/**")
    public ResponseEntity<Resource> serveFile(jakarta.servlet.http.HttpServletRequest request) throws Exception {
        String fullPath = request.getRequestURI();
        String relative = fullPath.substring("/api/files/".length());

        // decode spaces etc.
        relative = java.net.URLDecoder.decode(relative, java.nio.charset.StandardCharsets.UTF_8);

        Path filePath = Paths.get(uploadBaseDir, relative);
        Resource resource = new FileSystemResource(filePath);

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        String contentType = Files.probeContentType(filePath);
        if (contentType == null) contentType = "application/octet-stream";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filePath.getFileName() + "\"")
                .body(resource);
    }
    
// -------------------  VERIFICATION REGION START -------------------------------
    @LoginRequired
    @GetMapping("/verifier/dashboard")
    public String verifierDashboardPage() {
        return "forward:/Workflow/Verifier/verifier_dashboard.html";
    }

    @LoginRequired
    @GetMapping("/verifier/applications")
    public String verifierApplicationsPage() {
        return "forward:/Workflow/Verifier/verification_index.html";
    }
// -------------------  VERIFICATION REGION END -------------------------------

}