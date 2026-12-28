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
import java.util.stream.Collectors;

@Controller
public class WorkflowController {

    private final ContentMasterRepository contentRepo;
    private final DocumentMasterRepository docMasterRepo;
    private final DocumentDetailsRepository docDetailRepo;
    private final ApplicationFormRepository appFormRepo;
    private final UserRepository userRepo;
    private final ParameterMasterRepository paramRepo;
    private final StatusMasterRepository statusRepo;    

    @Value("${app.upload.base-dir}")
    private String uploadBaseDir;

    public WorkflowController(ContentMasterRepository contentRepo,
                          DocumentMasterRepository docMasterRepo,
                          DocumentDetailsRepository docDetailRepo,
                          ApplicationFormRepository appFormRepo,
                          UserRepository userRepo,
                          ParameterMasterRepository paramRepo,
                          StatusMasterRepository statusRepo) {
        this.contentRepo = contentRepo;
        this.docMasterRepo = docMasterRepo;
        this.docDetailRepo = docDetailRepo;
        this.appFormRepo = appFormRepo;
        this.userRepo = userRepo;
        this.paramRepo = paramRepo;
        this.statusRepo = statusRepo;        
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

            // 1. Declaration check
            String declarationAccepted = params.get("declarationAccepted");
            if (!"true".equalsIgnoreCase(declarationAccepted)) {
                throw new RuntimeException("कृपया घोषणा मान्य करा.");
            }

            // 2. Association check
            String organisingAuthority = params.get("organisingAuthority");
            String associationName = params.get("associationName");
            String associationAddress = params.get("associationAddress");
            String associationContactNo = params.get("associationContactNo");
            boolean isAssociation = "Association/Organization".equals(organisingAuthority);

            if (isAssociation) {
                if (associationName == null || associationName.trim().isEmpty()
                        || associationAddress == null || associationAddress.trim().isEmpty()
                        || associationContactNo == null || associationContactNo.trim().isEmpty()) {
                    throw new RuntimeException("कृपया असोसिएशनची माहिती भरा.");
                }
                MultipartFile parishisht = files.get("parishishtA");
                if (parishisht == null || parishisht.isEmpty()) {
                    throw new RuntimeException("कृपया परिशिष्ट \"अ\" अपलोड करा.");
                }
            }

            // 3. Load or create application form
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
            form.setOrganisingAuthority(organisingAuthority);
            form.setAgeGroup(params.get("ageGroup"));
            form.setTrackSuitSize(params.get("trackSuitSize"));
            form.setBankName(params.get("bankName"));
            form.setIfscCode(params.get("ifscCode"));
            form.setAccountName(params.get("accountName"));
            form.setAccountNo(params.get("accountNo"));
            form.setConfirmAccountNo(params.get("confirmAccountNo"));
            form.setAssociationName(isAssociation ? associationName : null);
            form.setAssociationAddress(isAssociation ? associationAddress : null);
            form.setAssociationContactNo(isAssociation ? associationContactNo : null);
            form.setStatusid(1);
            form.setCreatedby(userId);
            form.setUpdatedby(userId);
            form.setUpdatedAt(LocalDateTime.now());
            if (form.getCreatedAt() == null) form.setCreatedAt(LocalDateTime.now());
            ApplicationForm savedForm = appFormRepo.save(form);

            // 4. Save files
            for (Map.Entry<String, MultipartFile> entry : files.entrySet()) {
                MultipartFile file = entry.getValue();
                if (file == null || file.isEmpty()) continue;

                String fieldName = entry.getKey();
                // skip non-file keys (params map contains text values too)
                if (!isExpectedFileField(fieldName)) continue;
                if ("parishishtA".equals(fieldName) && !isAssociation) continue;

                validatePdf2MB(file);
                saveOrReplaceDocument(user, savedForm, file, fieldName);
            }

            res.put("success", true);
            res.put("message", "Application submitted successfully");
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    private boolean isExpectedFileField(String name) {
        return name.equals("aadharCard") || name.equals("bankPassbook")
                || name.equals("sportsCertificate") || name.equals("selfDeclaration")
                || name.equals("parishishtA");
    }

    private void validatePdf2MB(MultipartFile file) {
        String ct = file.getContentType();
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (ct == null || !ct.equalsIgnoreCase("application/pdf") || !name.endsWith(".pdf")) {
            throw new RuntimeException("Only PDF files are allowed.");
        }
        if (file.getSize() > 2L * 1024 * 1024) {
            throw new RuntimeException("Max size 2MB allowed.");
        }
    }

    private void saveOrReplaceDocument(User user, ApplicationForm form, MultipartFile file, String fieldName) throws Exception {
        String docMasterName = switch (fieldName) {
            case "aadharCard" -> "Aadhar Card";
            case "bankPassbook" -> "Bank Passbook";
            case "sportsCertificate" -> "Sports Certificate";
            case "selfDeclaration" -> "Self Declaration (signed)";
            case "parishishtA" -> "Parishisht \"A\" (for Association / Organization)";
            default -> fieldName;
        };

        DocumentMaster master = docMasterRepo.findByDocName(docMasterName)
                .orElseThrow(() -> new RuntimeException("Document master not found: " + docMasterName));

        // delete previous if re-upload for same application + doc type
        List<DocumentDetails> existing = docDetailRepo.findByUser_Id(user.getId());
        for (DocumentDetails old : existing) {
            if (old.getApplication() != null && old.getApplication().getId().equals(form.getId())
                    && old.getDocumentMaster().getId().equals(master.getId())) {
                Path oldPath = Paths.get(uploadBaseDir, old.getFilepath());
                Files.deleteIfExists(oldPath);
                docDetailRepo.delete(old);
            }
        }

        // folder: NMMCSports/<username>/<app_id>/<doc_subpath>/
        Path folder = Paths.get(uploadBaseDir, "NMMCSports",
                user.getUsername(), String.valueOf(form.getId()), master.getDocSubpath());
        Files.createDirectories(folder);
        Path target = folder.resolve(file.getOriginalFilename());
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        DocumentDetails details = new DocumentDetails();
        details.setFilename(file.getOriginalFilename());
        details.setFilepath("NMMCSports/" + user.getUsername() + "/" + form.getId() + "/"
                + master.getDocSubpath() + "/" + file.getOriginalFilename());
        details.setDocumentMaster(master);
        details.setUser(user);
        details.setApplication(form);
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
    // -------- VERIFIER PAGE ROUTES --------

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

    // -------- VERIFIER API: list applications by tab --------
    // tab = to_be_verified | verified | sent_back | all
    @ResponseBody
    @GetMapping("/api/verifier/applications")
    public Map<String, Object> verifierApplications(@RequestParam(defaultValue = "to_be_verified") String tab,
                                                    HttpSession session) {
        Map<String, Object> res = new HashMap<>();

        // Menu is only assigned to role 3; if any other role hits this, return empty — no error.
        Integer roleId = (Integer) session.getAttribute("roleId");
        if (roleId == null || roleId != 3) {
            res.put("success", true);
            res.put("rows", Collections.emptyList());
            res.put("counts", tabCounts());
            return res;
        }

        List<ApplicationForm> rows;
        switch (tab) {
            case "verified"  -> rows = appFormRepo.findByStatusidOrderByIdDesc(4);
            case "sent_back" -> rows = appFormRepo.findByStatusidOrderByIdDesc(2);
            case "all"       -> rows = appFormRepo.findAllByOrderByIdDesc();
            default          -> rows = appFormRepo.findByStatusidOrderByIdDesc(1);
        }

        // statusId -> StatusMaster (active only)
        Map<Integer, StatusMaster> statusMap = statusRepo.findAll().stream()
                .filter(s -> s.getIsActive() != null && s.getIsActive() == 1)
                .collect(Collectors.toMap(StatusMaster::getStatusId, s -> s, (a, b) -> a));

        List<Map<String, Object>> out = new ArrayList<>();
        for (ApplicationForm f : rows) {
            StatusMaster sm = f.getStatusid() != null ? statusMap.get(f.getStatusid()) : null;

            Map<String, Object> m = new HashMap<>();
            m.put("id", f.getId());
            m.put("appNo", f.getAppNo());
            m.put("schemeLevel", f.getAchievementLevel());
            m.put("sport", f.getSportType());
            m.put("age", f.getAgeGroup());
            m.put("competition", f.getAchievement());
            m.put("statusId", f.getStatusid());
            m.put("statusName", sm != null ? sm.getStatus() : "-");
            m.put("statusColor", sm != null ? sm.getStatusColor() : null);
            m.put("remark", f.getRemark() != null ? f.getRemark() : "");
            m.put("financialYear", f.getYear());
            out.add(m);
        }

        res.put("success", true);
        res.put("rows", out);
        res.put("counts", tabCounts());
        return res;
    }

    private Map<String, Object> tabCounts() {
        Map<String, Object> c = new HashMap<>();
        c.put("to_be_verified", appFormRepo.findByStatusidOrderByIdDesc(1).size());
        c.put("verified",       appFormRepo.findByStatusidOrderByIdDesc(4).size());
        c.put("sent_back",      appFormRepo.findByStatusidOrderByIdDesc(2).size());
        c.put("all",            appFormRepo.findAllByOrderByIdDesc().size());
        return c;
    }
// -------------------  VERIFICATION REGION END -------------------------------

}