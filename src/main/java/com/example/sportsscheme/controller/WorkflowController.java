package com.example.sportsscheme.controller;

import com.example.sportsscheme.config.LoginRequired;
import com.example.sportsscheme.entity.*;
import com.example.sportsscheme.repository.*;
import com.example.sportsscheme.service.ApplicationNumberService;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import com.example.sportsscheme.util.CryptoUtil;

@Controller
public class WorkflowController {

    private final ContentMasterRepository contentRepo;
    private final DocumentMasterRepository docMasterRepo;
    private final DocumentDetailsRepository docDetailRepo;
    private final ApplicationFormRepository appFormRepo;
    private final UserRepository userRepo;
    private final ParameterMasterRepository paramRepo;
    private final StatusMasterRepository statusRepo;
    private final ApplicationNumberService appNumberService;
    private final ApplicationFormHistoryRepository appFormHistoryRepo;
    private final DisbursalRepository disbursalRepo;

    private Integer decId(String enc) {
        try {
            return Integer.valueOf(CryptoUtil.dec(enc));
        } catch (Exception e) {
            throw new RuntimeException("Invalid application ID.");
        }
    }

    private String encAadhar(String plain) {
        if (plain == null || plain.isBlank())
            return null;
        return CryptoUtil.enc(plain.trim());
    }

    @Value("${app.upload.base-dir}")
    private String uploadBaseDir;

    public WorkflowController(ContentMasterRepository contentRepo,
            DocumentMasterRepository docMasterRepo,
            DocumentDetailsRepository docDetailRepo,
            ApplicationFormRepository appFormRepo,
            UserRepository userRepo,
            ParameterMasterRepository paramRepo,
            StatusMasterRepository statusRepo,
            ApplicationNumberService appNumberService,
            ApplicationFormHistoryRepository appFormHistoryRepo,
            DisbursalRepository disbursalRepo) {
        this.contentRepo = contentRepo;
        this.docMasterRepo = docMasterRepo;
        this.docDetailRepo = docDetailRepo;
        this.appFormRepo = appFormRepo;
        this.userRepo = userRepo;
        this.paramRepo = paramRepo;
        this.statusRepo = statusRepo; // <-- assign
        this.appNumberService = appNumberService;
        this.appFormHistoryRepo = appFormHistoryRepo;
        this.disbursalRepo = disbursalRepo;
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

    @LoginRequired
    @GetMapping("/application/edit")
    public String applicationEditPage() {
        return "forward:/Workflow/application-edit.html";
    }

    @LoginRequired
    @GetMapping("/application/view")
    public String applicationViewPage() {
        return "forward:/Workflow/application-view.html";
    }

    // -------- API: Content / Prefill / Submit --------

    @ResponseBody
    @GetMapping("/api/my/applications")
    public Map<String, Object> myApplications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String search,
            HttpSession session) {

        Map<String, Object> res = new HashMap<>();
        try {
            Integer userId = (Integer) session.getAttribute("userId");
            if (userId == null) {
                res.put("success", false);
                res.put("message", "Not logged in");
                return res;
            }

            List<ApplicationForm> all = appFormRepo.findByUser_IdOrderByIdDesc(userId);

            // Filter by search
            if (search != null && !search.trim().isEmpty()) {
                String q = search.trim().toLowerCase();
                all = all.stream().filter(f -> (f.getAppNo() != null && f.getAppNo().toLowerCase().contains(q))
                        || (f.getAchievementLevel() != null && f.getAchievementLevel().toLowerCase().contains(q))
                        || (f.getSportType() != null && f.getSportType().toLowerCase().contains(q))
                        || (f.getAchievement() != null && f.getAchievement().toLowerCase().contains(q))
                        || (f.getYear() != null && f.getYear().toLowerCase().contains(q))).toList();
            }

            int total = all.size();
            int totalPages = (int) Math.ceil((double) total / limit);
            if (totalPages == 0)
                totalPages = 1;
            if (page < 1)
                page = 1;
            if (page > totalPages)
                page = totalPages;

            int from = (page - 1) * limit;
            int to = Math.min(from + limit, total);
            List<ApplicationForm> pageRows = (from < to) ? all.subList(from, to) : Collections.emptyList();

            // status map
            Map<Integer, StatusMaster> statusMap = statusRepo.findAll().stream()
                    .collect(Collectors.toMap(StatusMaster::getStatusId, s -> s, (a, b) -> a));

            List<Map<String, Object>> rows = new ArrayList<>();
            for (ApplicationForm f : pageRows) {
                StatusMaster sm = f.getStatusid() != null ? statusMap.get(f.getStatusid()) : null;
                Map<String, Object> m = new HashMap<>();
                m.put("id", f.getId());
                m.put("appNo", f.getAppNo());
                m.put("year", f.getYear());
                m.put("achievementLevel", f.getAchievementLevel());
                m.put("sportType", f.getSportType());
                m.put("ageGroup", f.getAgeGroup());
                m.put("achievement", f.getAchievement());
                m.put("statusId", f.getStatusid());
                m.put("statusName", sm != null ? sm.getStatus() : "-");
                m.put("statusColor", sm != null ? sm.getStatusColor() : "#6c757d");
                m.put("remark", f.getRemark());
                m.put("encId", CryptoUtil.enc(String.valueOf(f.getId())));
                rows.add(m);
            }

            // Counts for top cards (all user's applications)
            Map<String, Object> counts = new HashMap<>();
            counts.put("total", total);
            counts.put("submitted", all.stream().filter(f -> f.getStatusid() != null && f.getStatusid() == 1).count());
            counts.put("draft", all.stream().filter(f -> f.getStatusid() != null && f.getStatusid() == 11).count());
            counts.put("sent_back", all.stream().filter(f -> f.getStatusid() != null && f.getStatusid() == 2).count());
            counts.put("corrected_resubmitted", all.stream().filter(f -> f.getStatusid() != null && f.getStatusid() == 3).count());
            counts.put("approved", all.stream().filter(f -> f.getStatusid() != null && f.getStatusid() == 5).count());
            
            res.put("success", true);
            res.put("rows", rows);
            res.put("page", page);
            res.put("limit", limit);
            res.put("total", total);
            res.put("totalPages", totalPages);
            res.put("counts", counts);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    @ResponseBody
    @GetMapping("/api/content/applicationform")
    public List<ContentMaster> getInstructions() {
        return contentRepo.findByApplicableFor("applicationform");
    }

    @ResponseBody
    @GetMapping("/api/application/prefill")
    public Map<String, Object> prefill(@RequestParam(required = false) String id, HttpSession session) {
        Integer realId = (id != null && !id.isBlank()) ? decId(id) : null;
        Integer userId = (Integer) session.getAttribute("userId");
        User user = userRepo.findById(userId).orElseThrow();
        Map<String, Object> res = new HashMap<>();
        res.put("firstName", user.getFirstName());
        res.put("middleName", user.getMiddleName());
        res.put("lastName", user.getLastName());
        res.put("fullName", user.getFullName());
        res.put("aadhar", user.getAadharEnc() != null && !user.getAadharEnc().isBlank()
                ? CryptoUtil.dec(user.getAadharEnc())
                : user.getAadhar());
        res.put("mobile", user.getPhone());
        res.put("username", user.getUsername());

        List<DocumentDetails> docs = docDetailRepo.findByUser_Id(userId);
        for (DocumentDetails d : docs) {
            if ("Applicant Photo".equals(d.getDocumentMaster().getDocName()))
                res.put("photoPath", d.getFilepath());
            if ("Applicant Signature".equals(d.getDocumentMaster().getDocName()))
                res.put("signaturePath", d.getFilepath());
        }

        if (realId != null) {
            appFormRepo.findByIdAndUser_Id(realId, userId).ifPresent(f -> {
                Map<String, Object> draft = new HashMap<>();
                draft.put("id", f.getId());
                draft.put("statusid", f.getStatusid());
                draft.put("year", f.getYear());
                draft.put("dob", f.getDob() != null ? f.getDob().toString() : "");
                draft.put("gender", f.getGender());
                draft.put("address", f.getAddress());
                draft.put("wardNo", f.getWardNo());
                draft.put("wardName", f.getWardName());
                draft.put("yearsInWard", f.getYearsInWard());
                draft.put("achievementLevel", f.getAchievementLevel());
                draft.put("sportType", f.getSportType());
                draft.put("achievement", f.getAchievement());
                draft.put("organisingAuthority", f.getOrganisingAuthority());
                draft.put("ageGroup", f.getAgeGroup());
                draft.put("trackSuitSize", f.getTrackSuitSize());
                draft.put("bankName", f.getBankName());
                draft.put("ifscCode", f.getIfscCode());
                draft.put("accountName", f.getAccountName());
                draft.put("accountNo", f.getAccountNo());
                draft.put("confirmAccountNo", f.getConfirmAccountNo());
                draft.put("associationName", f.getAssociationName());
                draft.put("associationAddress", f.getAssociationAddress());
                draft.put("associationContactNo", f.getAssociationContactNo());
                draft.put("appNo", f.getAppNo());
                draft.put("declarationAccepted", f.getDeclarationAccepted() != null && f.getDeclarationAccepted());
                draft.put("remark", f.getRemark());
                res.put("draft", draft);

                List<Map<String, Object>> docList = new ArrayList<>();
                for (DocumentDetails d : docs) {
                    if (d.getApplication() != null && d.getApplication().getId().equals(f.getId())) {
                        Map<String, Object> dm = new HashMap<>();
                        dm.put("docName", d.getDocumentMaster().getDocName());
                        dm.put("filename", d.getFilename());
                        dm.put("filepath", d.getFilepath());
                        dm.put("documentVerified", d.getDocumentVerified());
                        docList.add(dm);
                    }
                }
                res.put("documents", docList);
            });
        }

        return res;
    }

    @ResponseBody
    @PostMapping(value = "/api/application/submit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @org.springframework.transaction.annotation.Transactional
    public Map<String, Object> submitForm(@RequestParam Map<String, String> params,
            @RequestParam Map<String, MultipartFile> files,
            HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        try {
            Integer userId = (Integer) session.getAttribute("userId");
            User user = userRepo.findById(userId).orElseThrow();

            // Declaration check
            String declarationAccepted = params.get("declarationAccepted");
            if (!"true".equalsIgnoreCase(declarationAccepted)) {
                throw new RuntimeException("कृपया घोषणा मान्य करा.");
            }

            // Association check
            String organisingAuthority = params.get("organisingAuthority");
            boolean isAssociation = "Association/Organization".equals(organisingAuthority);
            if (isAssociation) {
                if (params.get("associationName") == null || params.get("associationName").trim().isEmpty()
                        || params.get("associationAddress") == null || params.get("associationAddress").trim().isEmpty()
                        || params.get("associationContactNo") == null
                        || params.get("associationContactNo").trim().isEmpty())
                    throw new RuntimeException("कृपया असोसिएशनची माहिती भरा.");
                MultipartFile p = files.get("parishishtA");
                if (p == null || p.isEmpty())
                    throw new RuntimeException("कृपया परिशिष्ट \"अ\" अपलोड करा.");
            }

            // IFSC validation
            String ifsc = params.get("ifscCode") == null
                    ? ""
                    : params.get("ifscCode").trim().toUpperCase();

            if (!ifsc.matches("^[A-Z]{4}0[A-Z0-9]{6}$")) {
                throw new RuntimeException(
                        "कृपया योग्य IFSC कोड टाका (उदा. SBIN0001234).");
            }

            // Account number validation
            String accNo = params.get("accountNo") == null
                    ? ""
                    : params.get("accountNo").trim();

            String accNoConfirm = params.get("confirmAccountNo") == null
                    ? ""
                    : params.get("confirmAccountNo").trim();

            if (accNo.isEmpty() || accNoConfirm.isEmpty()) {
                throw new RuntimeException("खाते क्रमांक आवश्यक आहे.");
            }

            if (!accNo.equals(accNoConfirm)) {
                throw new RuntimeException(
                        "खाते क्रमांक आणि खाते क्रमांक पुन्हा जुळत नाहीत.");
            }

            // Duplicate account number check
            if (appFormRepo.existsByAccountNoAndUser_IdNot(accNo, userId)) {
                throw new RuntimeException(
                        "हा खाते क्रमांक दुसऱ्या वापरकर्त्याने आधीच वापरला आहे.");
            }

            String chosenYear = params.get("year");
            List<ApplicationForm> sameYear = appFormRepo.findByUser_IdAndYear(userId, chosenYear);
            if (!sameYear.isEmpty()) {
                throw new RuntimeException(
                        "You have already filled the form for this year (Draft or Submitted). Please check your index.");
            }
            ApplicationForm form = new ApplicationForm();

            form.setUser(user);
            form.setUsername(user.getUsername());
            form.setYear(params.get("year"));
            form.setFirstName(params.get("firstName"));
            form.setMiddleName(params.get("middleName"));
            form.setLastName(params.get("lastName"));
            form.setFullName(params.get("fullName"));
            form.setAadhar(encAadhar(params.get("aadhar")));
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
            form.setIfscCode(ifsc);
            form.setAccountName(params.get("accountName"));
            form.setAccountNo(accNo);
            form.setConfirmAccountNo(accNoConfirm);
            form.setAssociationName(isAssociation ? params.get("associationName") : null);
            form.setAssociationAddress(isAssociation ? params.get("associationAddress") : null);
            form.setAssociationContactNo(isAssociation ? params.get("associationContactNo") : null);
            form.setStatusid(11); // still draft until FINAL SUBMIT
            boolean isNew = (form.getId() == null);
            if (form.getCreatedAt() == null) {
                form.setCreatedAt(LocalDateTime.now());
                form.setCreatedby(userId);
            }
            if (!isNew) {
                form.setUpdatedAt(LocalDateTime.now());
                form.setUpdatedby(userId);
            }
            // Do NOT generate app_no here

            form.setDeclarationAccepted(true);
            ApplicationForm savedForm = appFormRepo.save(form);

            for (Map.Entry<String, MultipartFile> entry : files.entrySet()) {
                String field = entry.getKey();
                MultipartFile file = entry.getValue();
                if (file == null || file.isEmpty())
                    continue;
                if (!field.equals("aadharCard") && !field.equals("bankPassbook")
                        && !field.equals("sportsCertificate") && !field.equals("selfDeclaration")
                        && !field.equals("parishishtA"))
                    continue;
                if ("parishishtA".equals(field) && !isAssociation)
                    continue;
                validatePdf2MB(file);
                saveOrReplaceDocument(user, savedForm, file, field);
            }

            res.put("success", true);
            res.put("message", "Application saved");
            res.put("formId", savedForm.getId());
            res.put("encId", CryptoUtil.enc(String.valueOf(savedForm.getId())));
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    private void validatePdf2MB(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please select a PDF file.");
        }

        if (file.getSize() > 2L * 1024 * 1024) {
            throw new RuntimeException("Max size 2MB allowed.");
        }

        String contentType = file.getContentType();
        String name = file.getOriginalFilename() == null
                ? ""
                : file.getOriginalFilename().toLowerCase();

        if (contentType == null
                || !contentType.equalsIgnoreCase("application/pdf")
                || !name.endsWith(".pdf")) {
            throw new RuntimeException("Only PDF files are allowed.");
        }

        byte[] fileBytes = file.getBytes();

        if (fileBytes.length < 5
                || fileBytes[0] != '%'
                || fileBytes[1] != 'P'
                || fileBytes[2] != 'D'
                || fileBytes[3] != 'F'
                || fileBytes[4] != '-') {
            throw new RuntimeException("Invalid PDF file.");
        }
    }

    private void saveOrReplaceDocument(User user, ApplicationForm form, MultipartFile file, String fieldName)
            throws Exception {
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

        String yearFolder = (form.getYear() == null || form.getYear().trim().isEmpty())
                ? "Unknown"
                : form.getYear().trim();

        // Path: NMMCSports/<username>/Forms/<year>/<doc_id>/<file>
        Path folder = Paths.get(uploadBaseDir, "NMMCSports",
                user.getUsername(), "Forms", yearFolder, String.valueOf(master.getId()));
        Files.createDirectories(folder);
        String storedFileName = UUID.randomUUID().toString() + ".pdf";
        Path target = folder.resolve(storedFileName);
        Files.copy(file.getInputStream(), target);

        DocumentDetails details = new DocumentDetails();
        details.setFilename(file.getOriginalFilename());
        details.setFilepath("NMMCSports/" + user.getUsername() + "/Forms/" + yearFolder
                + "/" + master.getId() + "/" + storedFileName);
        details.setDocumentMaster(master);
        details.setUser(user);
        details.setApplication(form);
        details.setUsername(user.getUsername());
        details.setYear(yearFolder);
        details.setDocumentVerified(null);
        details.setCreatedAt(LocalDateTime.now());
        details.setCreatedBy(user.getUsername());
        details.setUpdatedAt(LocalDateTime.now());
        details.setUpdatedBy(user.getUsername());
        docDetailRepo.save(details);
    }

    @ResponseBody
    @PostMapping(value = "/api/application/save-draft", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @org.springframework.transaction.annotation.Transactional
    public Map<String, Object> saveDraft(@RequestParam Map<String, String> params,
            @RequestParam Map<String, MultipartFile> files,
            HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        try {
            Integer userId = (Integer) session.getAttribute("userId");
            User user = userRepo.findById(userId).orElseThrow();

            // IFSC validation
            String ifsc = params.get("ifscCode") == null
                    ? ""
                    : params.get("ifscCode").trim().toUpperCase();

            if (!ifsc.matches("^[A-Z]{4}0[A-Z0-9]{6}$")) {
                throw new RuntimeException(
                        "कृपया योग्य IFSC कोड टाका (उदा. SBIN0001234).");
            }

            // Account number validation
            String accNo = params.get("accountNo") == null
                    ? ""
                    : params.get("accountNo").trim();

            String accNoConfirm = params.get("confirmAccountNo") == null
                    ? ""
                    : params.get("confirmAccountNo").trim();

            if (accNo.isEmpty() || accNoConfirm.isEmpty()) {
                throw new RuntimeException("खाते क्रमांक आवश्यक आहे.");
            }

            if (!accNo.equals(accNoConfirm)) {
                throw new RuntimeException(
                        "खाते क्रमांक आणि खाते क्रमांक पुन्हा जुळत नाहीत.");
            }

            // Duplicate account number check
            if (appFormRepo.existsByAccountNoAndUser_IdNot(accNo, userId)) {
                throw new RuntimeException(
                        "हा खाते क्रमांक दुसऱ्या वापरकर्त्याने आधीच वापरला आहे.");
            }

            String chosenYear = params.get("year");
            List<ApplicationForm> sameYear = appFormRepo.findByUser_IdAndYear(userId, chosenYear);
            if (!sameYear.isEmpty()) {
                throw new RuntimeException(
                        "You have already filled the form for this year (Draft or Submitted). Please check your index.");
            }
            ApplicationForm form = new ApplicationForm();

            form.setUser(user);
            form.setUsername(user.getUsername());
            form.setYear(params.get("year"));
            form.setFirstName(params.get("firstName"));
            form.setMiddleName(params.get("middleName"));
            form.setLastName(params.get("lastName"));
            form.setFullName(params.get("fullName"));
            form.setAadhar(encAadhar(params.get("aadhar")));
            form.setMobile(params.get("mobile"));
            if (params.get("dob") != null && !params.get("dob").isBlank())
                form.setDob(LocalDate.parse(params.get("dob")));
            form.setGender(params.get("gender"));
            form.setAddress(params.get("address"));
            form.setWardNo(params.get("wardNo"));
            form.setWardName(params.get("wardName"));
            if (params.get("yearsInWard") != null && !params.get("yearsInWard").isBlank())
                form.setYearsInWard(Integer.valueOf(params.get("yearsInWard")));
            form.setAchievementLevel(params.get("achievementLevel"));
            form.setSportType(params.get("sportType"));
            form.setAchievement(params.get("achievement"));
            form.setOrganisingAuthority(params.get("organisingAuthority"));
            form.setAgeGroup(params.get("ageGroup"));
            form.setTrackSuitSize(params.get("trackSuitSize"));
            form.setBankName(params.get("bankName"));
            form.setIfscCode(ifsc);
            form.setAccountName(params.get("accountName"));
            form.setAccountNo(accNo);
            form.setConfirmAccountNo(accNoConfirm);
            boolean isAssociation = "Association/Organization".equals(params.get("organisingAuthority"));
            form.setAssociationName(isAssociation ? params.get("associationName") : null);
            form.setAssociationAddress(isAssociation ? params.get("associationAddress") : null);
            form.setAssociationContactNo(isAssociation ? params.get("associationContactNo") : null);

            form.setStatusid(11); // Application Draft
            boolean isNew = (form.getId() == null);
            if (form.getCreatedAt() == null) {
                form.setCreatedAt(LocalDateTime.now());
                form.setCreatedby(userId);
            }
            if (!isNew) {
                form.setUpdatedAt(LocalDateTime.now());
                form.setUpdatedby(userId);
            }

            String declarationAccepted = params.get("declarationAccepted");
            form.setDeclarationAccepted("true".equalsIgnoreCase(declarationAccepted));

            ApplicationForm savedForm = appFormRepo.save(form);

            // Save any uploaded files (if any)
            for (Map.Entry<String, MultipartFile> entry : files.entrySet()) {
                String field = entry.getKey();
                MultipartFile file = entry.getValue();
                if (file == null || file.isEmpty())
                    continue;
                if (!field.equals("aadharCard") && !field.equals("bankPassbook")
                        && !field.equals("sportsCertificate") && !field.equals("selfDeclaration")
                        && !field.equals("parishishtA"))
                    continue;
                if ("parishishtA".equals(field) && !isAssociation)
                    continue;
                validatePdf2MB(file);
                saveOrReplaceDocument(user, savedForm, file, field);
            }

            res.put("success", true);
            res.put("message", "Draft saved");
            res.put("draftId", savedForm.getId());
            res.put("encId", CryptoUtil.enc(String.valueOf(savedForm.getId())));
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    @ResponseBody
    @PostMapping("/api/application/final-submit")
    @Transactional
    public Map<String, Object> finalSubmit(@RequestParam String id, HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        try {
            Integer realId = decId(id);
            Integer userId = (Integer) session.getAttribute("userId");
            User user = userRepo.findById(userId).orElseThrow();

            ApplicationForm form = appFormRepo.findByIdAndUser_Id(realId, userId)
                    .orElseThrow(() -> new RuntimeException("No application found to submit."));

            boolean sentBack = Integer.valueOf(2).equals(form.getStatusid());

            // skip document-existence check for sent-back re-submission
            if (!sentBack) {
                validateFinalDocuments(user, form);
            }

            if (form.getYear() == null || form.getYear().isBlank()
                    || form.getSportType() == null || form.getSportType().isBlank()
                    || form.getAccountNo() == null || form.getAccountNo().isBlank())
                throw new RuntimeException("कृपया सर्व आवश्यक माहिती भरा.");

            if (form.getAppNo() == null || form.getAppNo().trim().isEmpty()) {
                String appNo = appNumberService.getNextApplicationNumber(user.getUsername());
                form.setAppNo(appNo);
            }

            if (form.getDeclarationAccepted() == null || !form.getDeclarationAccepted()) {
                throw new RuntimeException("कृपया घोषणा मान्य करा.");
            }

            form.setStatusid(sentBack ? 3 : 1);
            form.setUpdatedAt(LocalDateTime.now());
            form.setUpdatedby(userId);
            appFormRepo.save(form);

            res.put("success", true);
            res.put("message", "Application submitted successfully");
            res.put("appNo", form.getAppNo());
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    private void validateFinalDocuments(User user, ApplicationForm form) {
        List<DocumentDetails> docs = docDetailRepo.findByUser_Id(user.getId());

        List<String> requiredDocNames = new ArrayList<>(List.of(
                "Aadhar Card",
                "Bank Passbook",
                "Sports Certificate",
                "Self Declaration (signed)"));

        boolean isAssociation = "Association/Organization".equals(form.getOrganisingAuthority());
        if (isAssociation) {
            requiredDocNames.add("Parishisht \"A\" (for Association / Organization)");
        }

        for (String docName : requiredDocNames) {
            boolean exists = docs.stream().anyMatch(d -> d.getApplication() != null
                    && d.getApplication().getId().equals(form.getId())
                    && d.getDocumentMaster().getDocName().equals(docName));
            if (!exists) {
                throw new RuntimeException("कृपया " + docName + " अपलोड करा.");
            }
        }
    }

    @ResponseBody
    @PostMapping(value = "/api/application/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public Map<String, Object> updateApplication(@RequestParam Map<String, String> params,
            @RequestParam Map<String, MultipartFile> files,
            HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        try {
            Integer userId = (Integer) session.getAttribute("userId");
            User user = userRepo.findById(userId).orElseThrow();

            String encId = params.get("id");
            if (encId == null || encId.isBlank())
                throw new RuntimeException("Application id is required.");
            Integer id = decId(encId);

            ApplicationForm form = appFormRepo.findByIdAndUser_Id(id, userId)
                    .orElseThrow(() -> new RuntimeException("Application not found."));

            // IFSC validation
            String ifsc = params.get("ifscCode") == null
                    ? ""
                    : params.get("ifscCode").trim().toUpperCase();

            if (!ifsc.matches("^[A-Z]{4}0[A-Z0-9]{6}$")) {
                throw new RuntimeException(
                        "कृपया योग्य IFSC कोड टाका (उदा. SBIN0001234).");
            }

            // Account number validation
            String accNo = params.get("accountNo") == null
                    ? ""
                    : params.get("accountNo").trim();

            String accNoConfirm = params.get("confirmAccountNo") == null
                    ? ""
                    : params.get("confirmAccountNo").trim();

            if (accNo.isEmpty() || accNoConfirm.isEmpty()) {
                throw new RuntimeException("खाते क्रमांक आवश्यक आहे.");
            }

            if (!accNo.equals(accNoConfirm)) {
                throw new RuntimeException(
                        "खाते क्रमांक आणि खाते क्रमांक पुन्हा जुळत नाहीत.");
            }

            // Check whether another user is already using this account number
            if (appFormRepo.existsByAccountNoAndUser_IdNot(accNo, userId)) {
                throw new RuntimeException(
                        "हा खाते क्रमांक दुसऱ्या वापरकर्त्याने आधीच वापरला आहे.");
            }

            String declarationAccepted = params.get("declarationAccepted");
            if (!"true".equalsIgnoreCase(declarationAccepted)) {
                throw new RuntimeException("कृपया घोषणा मान्य करा.");
            }

            String organisingAuthority = params.get("organisingAuthority");
            boolean isAssociation = "Association/Organization".equals(organisingAuthority);
            if (isAssociation) {
                if (params.get("associationName") == null || params.get("associationName").trim().isEmpty()
                        || params.get("associationAddress") == null || params.get("associationAddress").trim().isEmpty()
                        || params.get("associationContactNo") == null
                        || params.get("associationContactNo").trim().isEmpty())
                    throw new RuntimeException("कृपया असोसिएशनची माहिती भरा.");
                MultipartFile p = files.get("parishishtA");
                boolean hasNewParishisht = p != null && !p.isEmpty();
                boolean hasExistingParishisht = docDetailRepo.findByApplication_Id(id).stream()
                        .anyMatch(d -> d.getDocumentMaster() != null
                                && "Parishisht \"A\" (for Association / Organization)"
                                        .equals(d.getDocumentMaster().getDocName()));
                if (!hasNewParishisht && !hasExistingParishisht) {
                    throw new RuntimeException("कृपया परिशिष्ट \"अ\" अपलोड करा.");
                }
            }

            form.setFirstName(params.get("firstName"));
            form.setMiddleName(params.get("middleName"));
            form.setLastName(params.get("lastName"));
            form.setFullName(params.get("fullName"));
            form.setAadhar(encAadhar(params.get("aadhar")));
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
            form.setIfscCode(ifsc);
            form.setAccountName(params.get("accountName"));
            form.setAccountNo(accNo);
            form.setConfirmAccountNo(accNoConfirm);
            form.setAssociationName(isAssociation ? params.get("associationName") : null);
            form.setAssociationAddress(isAssociation ? params.get("associationAddress") : null);
            form.setAssociationContactNo(isAssociation ? params.get("associationContactNo") : null);
            form.setDeclarationAccepted(true);
            if (!Integer.valueOf(2).equals(form.getStatusid())) {
                form.setStatusid(11);
            }
            form.setUpdatedAt(LocalDateTime.now());
            form.setUpdatedby(userId);

            ApplicationForm savedForm = appFormRepo.save(form);

            for (Map.Entry<String, MultipartFile> entry : files.entrySet()) {
                String field = entry.getKey();
                MultipartFile file = entry.getValue();
                if (file == null || file.isEmpty())
                    continue;
                if (!field.equals("aadharCard") && !field.equals("bankPassbook")
                        && !field.equals("sportsCertificate") && !field.equals("selfDeclaration")
                        && !field.equals("parishishtA"))
                    continue;
                if ("parishishtA".equals(field) && !isAssociation)
                    continue;
                validatePdf2MB(file);
                saveOrReplaceDocument(user, savedForm, file, field);
            }

            res.put("success", true);
            res.put("message", "Application updated");
            res.put("formId", savedForm.getId());
            res.put("encId", CryptoUtil.enc(String.valueOf(savedForm.getId())));
        } catch (Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    @ResponseBody
    @PostMapping(value = "/api/application/update-draft", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public Map<String, Object> updateDraft(@RequestParam Map<String, String> params,
            @RequestParam Map<String, MultipartFile> files,
            HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        try {
            Integer userId = (Integer) session.getAttribute("userId");
            User user = userRepo.findById(userId).orElseThrow();

            String encId = params.get("id");
            if (encId == null || encId.isBlank())
                throw new RuntimeException("Application id is required.");
            Integer id = decId(encId);

            ApplicationForm form = appFormRepo.findByIdAndUser_Id(id, userId)
                    .orElseThrow(() -> new RuntimeException("Application not found."));

            // IFSC validation
            String ifsc = params.get("ifscCode") == null
                    ? ""
                    : params.get("ifscCode").trim().toUpperCase();

            if (!ifsc.matches("^[A-Z]{4}0[A-Z0-9]{6}$")) {
                throw new RuntimeException(
                        "कृपया योग्य IFSC कोड टाका (उदा. SBIN0001234).");
            }

            // Account number validation
            String accNo = params.get("accountNo") == null
                    ? ""
                    : params.get("accountNo").trim();

            String accNoConfirm = params.get("confirmAccountNo") == null
                    ? ""
                    : params.get("confirmAccountNo").trim();

            if (accNo.isEmpty() || accNoConfirm.isEmpty()) {
                throw new RuntimeException("खाते क्रमांक आवश्यक आहे.");
            }

            if (!accNo.equals(accNoConfirm)) {
                throw new RuntimeException(
                        "खाते क्रमांक आणि खाते क्रमांक पुन्हा जुळत नाहीत.");
            }

            // Check whether another user is already using this account number
            if (appFormRepo.existsByAccountNoAndUser_IdNot(accNo, userId)) {
                throw new RuntimeException(
                        "हा खाते क्रमांक दुसऱ्या वापरकर्त्याने आधीच वापरला आहे.");
            }

            form.setFirstName(params.get("firstName"));
            form.setMiddleName(params.get("middleName"));
            form.setLastName(params.get("lastName"));
            form.setFullName(params.get("fullName"));
            form.setAadhar(encAadhar(params.get("aadhar")));
            form.setMobile(params.get("mobile"));
            if (params.get("dob") != null && !params.get("dob").isBlank())
                form.setDob(LocalDate.parse(params.get("dob")));
            form.setGender(params.get("gender"));
            form.setAddress(params.get("address"));
            form.setWardNo(params.get("wardNo"));
            form.setWardName(params.get("wardName"));
            if (params.get("yearsInWard") != null && !params.get("yearsInWard").isBlank())
                form.setYearsInWard(Integer.valueOf(params.get("yearsInWard")));
            form.setAchievementLevel(params.get("achievementLevel"));
            form.setSportType(params.get("sportType"));
            form.setAchievement(params.get("achievement"));
            form.setOrganisingAuthority(params.get("organisingAuthority"));
            form.setAgeGroup(params.get("ageGroup"));
            form.setTrackSuitSize(params.get("trackSuitSize"));
            form.setBankName(params.get("bankName"));
            form.setIfscCode(ifsc);
            form.setAccountName(params.get("accountName"));
            form.setAccountNo(accNo);
            form.setConfirmAccountNo(accNoConfirm);
            boolean isAssociation = "Association/Organization".equals(params.get("organisingAuthority"));
            form.setAssociationName(isAssociation ? params.get("associationName") : null);
            form.setAssociationAddress(isAssociation ? params.get("associationAddress") : null);
            form.setAssociationContactNo(isAssociation ? params.get("associationContactNo") : null);
            form.setDeclarationAccepted("true".equalsIgnoreCase(params.get("declarationAccepted")));
            form.setStatusid(11);
            form.setUpdatedAt(LocalDateTime.now());
            form.setUpdatedby(userId);

            ApplicationForm savedForm = appFormRepo.save(form);

            for (Map.Entry<String, MultipartFile> entry : files.entrySet()) {
                String field = entry.getKey();
                MultipartFile file = entry.getValue();
                if (file == null || file.isEmpty())
                    continue;
                if (!field.equals("aadharCard") && !field.equals("bankPassbook")
                        && !field.equals("sportsCertificate") && !field.equals("selfDeclaration")
                        && !field.equals("parishishtA"))
                    continue;
                if ("parishishtA".equals(field) && !isAssociation)
                    continue;
                validatePdf2MB(file);
                saveOrReplaceDocument(user, savedForm, file, field);
            }

            res.put("success", true);
            res.put("message", "Draft updated");
            res.put("draftId", savedForm.getId());
            res.put("encId", CryptoUtil.enc(String.valueOf(savedForm.getId())));
        } catch (Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    @ResponseBody
    @GetMapping("/api/application/view")
    public Map<String, Object> viewApplication(@RequestParam String id, HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        try {
            Integer realId = decId(id);
            Integer userId = (Integer) session.getAttribute("userId");
            ApplicationForm form = appFormRepo.findByIdAndUser_Id(realId, userId)
                    .orElseThrow(() -> new RuntimeException("Application not found"));
            res.put("success", true);
            res.put("id", form.getId());
            res.put("appNo", form.getAppNo());
            res.put("statusid", form.getStatusid());
            res.put("year", form.getYear());
            res.put("firstName", form.getFirstName());
            res.put("middleName", form.getMiddleName());
            res.put("lastName", form.getLastName());
            res.put("fullName", form.getFullName());
            res.put("aadhar", form.getAadhar());
            res.put("mobile", form.getMobile());
            res.put("dob", form.getDob() != null ? form.getDob().toString() : "");
            res.put("gender", form.getGender());
            res.put("address", form.getAddress());
            res.put("wardNo", form.getWardNo());
            res.put("wardName", form.getWardName());
            res.put("yearsInWard", form.getYearsInWard());
            res.put("achievementLevel", form.getAchievementLevel());
            res.put("sportType", form.getSportType());
            res.put("achievement", form.getAchievement());
            res.put("organisingAuthority", form.getOrganisingAuthority());
            res.put("ageGroup", form.getAgeGroup());
            res.put("trackSuitSize", form.getTrackSuitSize());
            res.put("bankName", form.getBankName());
            res.put("ifscCode", form.getIfscCode());
            res.put("accountName", form.getAccountName());
            res.put("accountNo", form.getAccountNo());
            res.put("confirmAccountNo", form.getConfirmAccountNo());
            res.put("associationName", form.getAssociationName());
            res.put("associationAddress", form.getAssociationAddress());
            res.put("associationContactNo", form.getAssociationContactNo());
            res.put("remark", form.getRemark());
            res.put("declarationAccepted", form.getDeclarationAccepted() != null && form.getDeclarationAccepted());

            // documents attached
            List<DocumentDetails> docs = docDetailRepo.findByUser_Id(userId);
            List<Map<String, Object>> docList = new ArrayList<>();
            for (DocumentDetails d : docs) {
                if (d.getApplication() != null && d.getApplication().getId().equals(form.getId())) {
                    Map<String, Object> dm = new HashMap<>();
                    dm.put("docName", d.getDocumentMaster().getDocName());
                    dm.put("filename", d.getFilename());
                    dm.put("filepath", d.getFilepath());
                    docList.add(dm);
                }
            }
            res.put("documents", docList);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    @ResponseBody
    @GetMapping("/api/application/check-year")
    public Map<String, Object> checkYear(@RequestParam String year, HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        try {
            Integer userId = (Integer) session.getAttribute("userId");
            if (userId == null) {
                res.put("exists", false);
                return res;
            }
            List<ApplicationForm> found = appFormRepo.findByUser_IdAndYear(userId, year);
            // Check if any existing (draft or submitted) for this year
            boolean exists = !found.isEmpty();
            String status = exists ? String.valueOf(found.get(0).getStatusid()) : "";
            res.put("exists", exists);
            res.put("statusId", status);
        } catch (Exception e) {
            res.put("exists", false);
            res.put("error", e.getMessage());
        }
        return res;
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
        if (contentType == null)
            contentType = "application/octet-stream";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filePath.getFileName() + "\"")
                .body(resource);
    }

    // ------------------- VERIFICATION REGION START -------------------------------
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
    @LoginRequired
    @ResponseBody
    @GetMapping("/api/verifier/applications")
    public Map<String, Object> verifierApplications(@RequestParam(defaultValue = "to_be_verified") String tab,
            HttpSession session) {
        Map<String, Object> res = new HashMap<>();

        // Menu is only assigned to role 3; if any other role hits this, return empty —
        // no error.
        Integer roleId = (Integer) session.getAttribute("roleId");
        if (roleId == null || roleId != 3) {
            res.put("success", true);
            res.put("rows", Collections.emptyList());
            res.put("counts", tabCounts());
            return res;
        }

        List<ApplicationForm> rows;
        switch (tab) {
            case "verified" -> rows = appFormRepo.findByStatusidOrderByIdDesc(4);
            case "reject" -> rows = appFormRepo.findByStatusidOrderByIdDesc(7);
            case "sent_back" -> rows = appFormRepo.findByStatusidOrderByIdDesc(2);
            case "all" -> rows = appFormRepo.findAllByOrderByIdDesc();
            default -> rows = appFormRepo.findByStatusidInOrderByIdDesc(
                    Arrays.asList(1, 3, 9));
        }

        // statusId -> StatusMaster (active only)
        Map<Integer, StatusMaster> statusMap = statusRepo.findAll().stream()
                .filter(s -> s.getIsActive() != null && s.getIsActive() == 1)
                .collect(Collectors.toMap(StatusMaster::getStatusId, s -> s, (a, b) -> a));

        List<Map<String, Object>> out = new ArrayList<>();
        for (ApplicationForm f : rows) {
            StatusMaster sm = f.getStatusid() != null ? statusMap.get(f.getStatusid()) : null;

            Map<String, Object> m = new HashMap<>();
            m.put("id", CryptoUtil.enc(String.valueOf(f.getId())));
            m.put("appNo", f.getAppNo());
            m.put("fullName", f.getFullName());
            m.put("schemeLevel", f.getAchievementLevel());
            m.put("sport", f.getSportType());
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
        c.put("to_be_verified", appFormRepo.findByStatusidInOrderByIdDesc(
                Arrays.asList(1, 3, 9)).size());
        c.put("verified", appFormRepo.findByStatusidOrderByIdDesc(4).size());
        c.put("reject", appFormRepo.findByStatusidOrderByIdDesc(7).size());
        c.put("sent_back", appFormRepo.findByStatusidOrderByIdDesc(2).size());
        c.put("all", appFormRepo.findAllByOrderByIdDesc().size());
        return c;
    }

    // -------- API: Remarks history for an application (from
    // application_form_history) --------
    @LoginRequired
    @ResponseBody
    @GetMapping("/api/verifier/application/{id}/remarks-history")
    public Map<String, Object> verifierRemarksHistory(@PathVariable String id, HttpSession session) {
        Map<String, Object> res = new HashMap<>();

        Integer roleId = (Integer) session.getAttribute("roleId");
        if (roleId == null || roleId != 3) {
            res.put("success", false);
            res.put("message", "Not authorised.");
            return res;
        }

        Integer realId = decId(id);

        List<ApplicationFormHistory> hist = appFormHistoryRepo.findByApplicationFormIdOrderByActionDateDesc(realId);

        List<String> remarks = new ArrayList<>();
        for (ApplicationFormHistory h : hist) {
            if (h.getRemark() != null && !h.getRemark().trim().isEmpty()) {
                remarks.add(h.getRemark().trim());
            }
        }

        res.put("success", true);
        res.put("remarks", remarks);
        return res;
    }

    // -------- VERIFIER PAGE: Verify one application --------

    @LoginRequired
    @GetMapping("/verifier/verify/{id}")
    public String verifierVerifyPage(@PathVariable String id) {
        return "forward:/Workflow/Verifier/verification_verify.html";
    }

    // -------- API: load one application with details + documents --------
    @LoginRequired
    @ResponseBody
    @GetMapping("/api/verifier/application/{id}")
    public Map<String, Object> verifierApplicationDetail(@PathVariable String id, HttpSession session) {
        Map<String, Object> res = new HashMap<>();

        Integer roleId = (Integer) session.getAttribute("roleId");
        if (roleId == null || roleId != 3) {
            res.put("success", false);
            res.put("message", "Not authorised.");
            return res;
        }

        Integer realId = decId(id);

        ApplicationForm f = appFormRepo.findById(realId).orElse(null);
        if (f == null) {
            res.put("success", false);
            res.put("message", "Application not found.");
            return res;
        }

        StatusMaster sm = f.getStatusid() != null
                ? statusRepo.findById(f.getStatusid()).orElse(null)
                : null;

        Map<String, Object> form = new HashMap<>();
        form.put("id", f.getId()); // plain — not a URL id
        form.put("appNo", f.getAppNo());
        form.put("year", f.getYear());
        form.put("firstName", f.getFirstName());
        form.put("middleName", f.getMiddleName());
        form.put("lastName", f.getLastName());
        form.put("fullName", f.getFullName());
        String plainAadhar = "";
        try {
            plainAadhar = CryptoUtil.dec(f.getAadhar());
        } catch (Exception e) {
            plainAadhar = f.getAadhar() != null ? f.getAadhar() : "";
        }
        form.put("aadhar", plainAadhar);
        form.put("mobile", f.getMobile());
        form.put("dob", f.getDob() != null
                ? f.getDob().format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"))
                : null);
        form.put("gender", f.getGender());
        form.put("address", f.getAddress());
        form.put("wardNo", f.getWardNo());
        form.put("wardName", f.getWardName());
        form.put("yearsInWard", f.getYearsInWard());
        form.put("achievementLevel", f.getAchievementLevel());
        form.put("sportType", f.getSportType());
        form.put("achievement", f.getAchievement());
        form.put("organisingAuthority", f.getOrganisingAuthority());
        form.put("ageGroup", f.getAgeGroup());
        form.put("trackSuitSize", f.getTrackSuitSize());
        form.put("bankName", f.getBankName());
        form.put("branch", f.getBranch());
        form.put("ifscCode", f.getIfscCode());
        form.put("accountName", f.getAccountName());
        form.put("accountNo", f.getAccountNo());
        form.put("associationName", f.getAssociationName());
        form.put("associationAddress", f.getAssociationAddress());
        form.put("associationContactNo", f.getAssociationContactNo());
        form.put("remark", f.getRemark());
        form.put("statusId", f.getStatusid());
        form.put("statusName", sm != null ? sm.getStatus() : "-");
        form.put("statusColor", sm != null ? sm.getStatusColor() : null);
        form.put("l1name", f.getL1name());
        form.put("l1date", f.getL1date() != null ? f.getL1date().toString() : null);
        form.put("isAssociation",
                "Association/Organization".equals(f.getOrganisingAuthority()));
        res.put("form", form);

        // Documents
        List<Map<String, Object>> docOut = new ArrayList<>();

        // 1) Photo (doc_id = 1) and Signature (doc_id = 2) — fetched by user_id
        Integer appUserId = f.getUser() != null ? f.getUser().getId() : null;
        if (appUserId != null) {
            List<DocumentDetails> userDocs = docDetailRepo.findByUser_Id(appUserId);
            for (DocumentDetails d : userDocs) {
                DocumentMaster dm = d.getDocumentMaster();
                if (dm == null)
                    continue;
                Integer dmId = dm.getId();
                if (dmId == null || (dmId != 1 && dmId != 2))
                    continue;

                Map<String, Object> m = new HashMap<>();
                m.put("id", CryptoUtil.enc(String.valueOf(d.getId()))); // <-- changed (encrypt doc row id)
                m.put("docId", dmId);
                m.put("docName", dm.getDocName());
                m.put("filename", d.getFilename());
                m.put("filepath", d.getFilepath());
                String encPath = CryptoUtil.enc(d.getFilepath());
                m.put("viewUrl", "/document/view?path=" + java.net.URLEncoder.encode(encPath, java.nio.charset.StandardCharsets.UTF_8));                
                m.put("documentVerified", d.getDocumentVerified() != null ? d.getDocumentVerified() : 0);
                docOut.add(m);
            }
        }

        // 2) All other documents — fetched by application_id
        List<DocumentDetails> docs = docDetailRepo.findByApplication_Id(realId);
        for (DocumentDetails d : docs) {
            DocumentMaster dm = d.getDocumentMaster();
            if (dm != null && dm.getId() != null && (dm.getId() == 1 || dm.getId() == 2)) {
                continue;
            }
            Map<String, Object> m = new HashMap<>();
            m.put("id", CryptoUtil.enc(String.valueOf(d.getId()))); // <-- changed (encrypt doc row id)
            m.put("docId", dm != null ? dm.getId() : null);
            m.put("docName", dm != null ? dm.getDocName() : "-");
            m.put("filename", d.getFilename());
            m.put("filepath", d.getFilepath());
            String encPath = CryptoUtil.enc(d.getFilepath());
            m.put("viewUrl", "/document/view?path=" + java.net.URLEncoder.encode(encPath, java.nio.charset.StandardCharsets.UTF_8));
            m.put("documentVerified", d.getDocumentVerified() != null ? d.getDocumentVerified() : 0);
            docOut.add(m);
        }

        res.put("documents", docOut);
        res.put("success", true);
        return res;
    }

    // -------- API: save decision + toggle states + remark --------
    @LoginRequired
    @ResponseBody
    @PostMapping("/api/verifier/application/{id}/decision")
    @Transactional
    public Map<String, Object> verifierDecision(@PathVariable String id,
            @RequestBody Map<String, Object> body,
            HttpSession session) {
        Map<String, Object> res = new HashMap<>();

        Integer roleId = (Integer) session.getAttribute("roleId");
        Integer verifierId = (Integer) session.getAttribute("userId");
        String verifierName = (String) session.getAttribute("fullName");
        if (roleId == null || roleId != 3) {
            res.put("success", false);
            res.put("message", "Not authorised.");
            return res;
        }

        try {
            Integer realId = decId(id);

            String action = String.valueOf(body.getOrDefault("action", ""));
            String remark = body.get("remark") == null ? "" : String.valueOf(body.get("remark")).trim();

            int newStatus;
            switch (action) {
                case "verify" -> newStatus = 4;
                case "sent_back" -> newStatus = 2;
                case "reject" -> newStatus = 7;
                default -> throw new RuntimeException("Invalid action.");
            }

            if (remark.isEmpty()) {
                throw new RuntimeException("Remark is mandatory.");
            }

            ApplicationForm f = appFormRepo.findById(realId)
                    .orElseThrow(() -> new RuntimeException("Application not found."));

            // Save toggles: body.docStates = [{ id: <encrypted document_details.id>,
            // verified: 0|1 }, ...]
            Object dsObj = body.get("docStates");
            if (dsObj instanceof List<?> list) {
                List<DocumentDetails> docs = docDetailRepo.findByApplication_Id(realId);
                Map<Integer, DocumentDetails> docById = new HashMap<>();
                for (DocumentDetails d : docs)
                    docById.put(d.getId(), d);

                for (Object o : list) {
                    if (!(o instanceof Map<?, ?> row))
                        continue;
                    Object idObj = row.get("id");
                    Object vObj = row.get("verified");
                    if (idObj == null || vObj == null)
                        continue;
                    Integer docRowId = decId(String.valueOf(idObj)); // <-- changed (decrypt doc row id)
                    Integer verifiedVal = Integer.valueOf(String.valueOf(vObj));
                    DocumentDetails d = docById.get(docRowId);
                    if (d == null)
                        continue;
                    d.setDocumentVerified(verifiedVal == 1 ? 1 : 0);
                    d.setUpdatedAt(LocalDateTime.now());
                    d.setUpdatedBy(verifierName != null ? verifierName : "verifier");
                    docDetailRepo.save(d);
                }
            }

            f.setStatusid(newStatus);
            f.setRemark(remark);
            f.setL1name(verifierName != null ? verifierName : "verifier");
            f.setL1date(LocalDateTime.now());
            f.setUpdatedby(verifierId);
            f.setUpdatedAt(LocalDateTime.now());
            appFormRepo.save(f);

            res.put("success", true);
            res.put("message", "Saved.");
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    // -------- API: Existing remarks (for dropdown) --------
    @LoginRequired
    @ResponseBody
    @GetMapping("/api/verifier/remarks")
    public Map<String, Object> verifierRemarks(HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        Integer roleId = (Integer) session.getAttribute("roleId");
        if (roleId == null || roleId != 3) {
            res.put("success", false);
            res.put("remarks", Collections.emptyList());
            return res;
        }
        res.put("success", true);
        res.put("remarks", appFormRepo.findDistinctRemarks());
        return res;
    }

    // -------- API: Check History by Name & Aadhar (for one application) --------
    @LoginRequired
    @ResponseBody
    @GetMapping("/api/verifier/application/{id}/history")
    public Map<String, Object> verifierApplicationHistory(@PathVariable String id, HttpSession session) {
        Map<String, Object> res = new HashMap<>();

        Integer roleId = (Integer) session.getAttribute("roleId");
        if (roleId == null || roleId != 3) {
            res.put("success", false);
            res.put("message", "Not authorised.");
            return res;
        }

        Integer realId = decId(id);

        ApplicationForm current = appFormRepo.findById(realId).orElse(null);
        if (current == null) {
            res.put("success", false);
            res.put("message", "Application not found.");
            return res;
        }

        // statusId -> name (active only)
        Map<Integer, String> statusNames = new HashMap<>();
        for (StatusMaster s : statusRepo.findAll()) {
            if (s.getIsActive() != null && s.getIsActive() == 1) {
                statusNames.put(s.getStatusId(), s.getStatus());
            }
        }

        List<ApplicationForm> byName = (current.getFullName() != null && !current.getFullName().isBlank())
                ? appFormRepo.findByFullNameIgnoreCaseOrderByIdDesc(current.getFullName().trim())
                : Collections.emptyList();

        List<ApplicationForm> byAadhar = (current.getAadhar() != null && !current.getAadhar().isBlank())
                ? appFormRepo.findByAadharOrderByIdDesc(current.getAadhar().trim())
                : Collections.emptyList();

        res.put("success", true);
        res.put("searchName", current.getFullName());
        String plainSearchAadhar;
        try {
            plainSearchAadhar = CryptoUtil.dec(current.getAadhar());
        } catch (Exception e) {
            plainSearchAadhar = current.getAadhar() != null ? current.getAadhar() : "";
        }
        res.put("searchAadhar", plainSearchAadhar);
        res.put("byName", toHistoryRows(byName, current.getId(), statusNames));
        res.put("byAadhar", toHistoryRows(byAadhar, current.getId(), statusNames));
        return res;
    }

    private List<Map<String, Object>> toHistoryRows(List<ApplicationForm> rows,
            Integer currentId,
            Map<Integer, String> statusNames) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (ApplicationForm f : rows) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", f.getId());
            m.put("isCurrent", f.getId().equals(currentId));
            m.put("fullName", f.getFullName());
            String plainAadhar;
            try {
                plainAadhar = CryptoUtil.dec(f.getAadhar());
            } catch (Exception e) {
                plainAadhar = f.getAadhar() != null ? f.getAadhar() : "";
            }
            m.put("aadhar", plainAadhar);
            m.put("appNo", f.getAppNo());
            m.put("schemeLevel", f.getAchievementLevel());
            m.put("sport", f.getSportType());
            m.put("age", f.getAgeGroup());
            m.put("competition", f.getAchievement());
            m.put("financialYear", f.getYear());
            m.put("statusId", f.getStatusid());
            m.put("statusName", statusNames.getOrDefault(f.getStatusid(), "-"));
            out.add(m);
        }
        return out;
    }

    @LoginRequired
    @GetMapping("/verifier/view/{id}")
    public String verifierViewPage(@PathVariable String id) {
        return "forward:/Workflow/Verifier/verification_view.html";
    }

    @LoginRequired
    @ResponseBody
    @GetMapping("/api/verifier/dashboard")
    public Map<String, Object> verifierDashboardData(@RequestParam(defaultValue = "") String year,
            HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        List<Map<String, Object>> rows = new ArrayList<>();
        res.put("years", Collections.emptyList());
        res.put("sports", Collections.emptyList());
        res.put("rows", rows);

        Integer roleId = (Integer) session.getAttribute("roleId");
        if (roleId == null || roleId != 3) {
            return res;
        }

        for (Object[] r : appFormRepo.dashboardCounts(year)) {
            Map<String, Object> m = new HashMap<>();
            m.put("sport", r[0]);
            m.put("statusId", r[1]);
            m.put("count", r[2]);
            rows.add(m);
        }
        res.put("years", paramRepo.findActiveValues("Year"));
        res.put("sports", paramRepo.findActiveValues("Game"));
        return res;
    }

    // ------------------- VERIFICATION REGION END -------------------------------

    // ------------------- APPROVER REGION START -------------------------------

    @LoginRequired
    @GetMapping("/approver/dashboard")
    public String approverDashboardPage() {
        return "forward:/Workflow/Approver/approver_dashboard.html";
    }

    @LoginRequired
    @GetMapping("/approver/applications")
    public String approverApplicationsPage() {
        return "forward:/Workflow/Approver/approver_index.html";
    }

    @LoginRequired
    @ResponseBody
    @GetMapping("/api/approver/applications")
    public Map<String, Object> approverApplications(@RequestParam(defaultValue = "to_be_approved") String tab,
            HttpSession session) {
        Map<String, Object> res = new HashMap<>();

        Integer roleId = (Integer) session.getAttribute("roleId");
        if (roleId == null || roleId != 4) {
            res.put("success", true);
            res.put("rows", Collections.emptyList());
            res.put("counts", approverTabCounts());
            return res;
        }

        List<ApplicationForm> rows;
        switch (tab) {
            case "approved" -> rows = appFormRepo.findByStatusidOrderByIdDesc(5);
            case "recommend_reject" -> rows = appFormRepo.findByStatusidOrderByIdDesc(7);
            case "sent_back" -> rows = appFormRepo.findByStatusidOrderByIdDesc(9);
            case "rejected" -> rows = appFormRepo.findByStatusidOrderByIdDesc(6);
            case "all" -> rows = appFormRepo.findAllByOrderByIdDesc();
            default -> rows = appFormRepo.findByStatusidOrderByIdDesc(4); // to_be_approved
        }

        Map<Integer, StatusMaster> statusMap = statusRepo.findAll().stream()
                .filter(s -> s.getIsActive() != null && s.getIsActive() == 1)
                .collect(Collectors.toMap(StatusMaster::getStatusId, s -> s, (a, b) -> a));

        List<Map<String, Object>> out = new ArrayList<>();
        for (ApplicationForm f : rows) {
            StatusMaster sm = f.getStatusid() != null ? statusMap.get(f.getStatusid()) : null;

            Map<String, Object> m = new HashMap<>();
            m.put("id", CryptoUtil.enc(String.valueOf(f.getId())));
            m.put("appNo", f.getAppNo());
            m.put("fullName", f.getFullName());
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
        res.put("counts", approverTabCounts());
        return res;
    }

    private Map<String, Object> approverTabCounts() {
        Map<String, Object> c = new HashMap<>();
        c.put("to_be_approved", appFormRepo.findByStatusidOrderByIdDesc(4).size());
        c.put("approved", appFormRepo.findByStatusidOrderByIdDesc(5).size());
        c.put("recommend_reject", appFormRepo.findByStatusidOrderByIdDesc(7).size());
        c.put("sent_back", appFormRepo.findByStatusidOrderByIdDesc(9).size());
        c.put("rejected", appFormRepo.findByStatusidOrderByIdDesc(6).size());
        c.put("all", appFormRepo.findAllByOrderByIdDesc().size());
        return c;
    }

    // -------- Bulk / single decision (approve / reject) --------
    @LoginRequired
    @ResponseBody
    @PostMapping("/api/approver/applications/decision")
    @Transactional
    public Map<String, Object> approverDecision(@RequestBody Map<String, Object> body,
            HttpSession session) {
        Map<String, Object> res = new HashMap<>();

        Integer roleId = (Integer) session.getAttribute("roleId");
        Integer approverId = (Integer) session.getAttribute("userId");
        if (roleId == null || roleId != 4) {
            res.put("success", false);
            res.put("message", "Not authorised.");
            return res;
        }

        try {
            String action = String.valueOf(body.getOrDefault("action", "")); // approve | reject
            int newStatus;
            if ("approve".equals(action)) {
                newStatus = 5; // Approved
            } else if ("reject".equals(action)) {
                newStatus = 6; // Rejected
            } else {
                throw new RuntimeException("Invalid action.");
            }

            Object idsObj = body.get("ids");
            if (!(idsObj instanceof List<?> idList) || idList.isEmpty()) {
                throw new RuntimeException("No applications selected.");
            }

            LocalDateTime now = LocalDateTime.now();
            int updated = 0;

            for (Object idObj : idList) {
                Integer appId = decId(String.valueOf(idObj));
                ApplicationForm f = appFormRepo.findById(appId).orElse(null);
                if (f == null)
                    continue;

                f.setStatusid(newStatus);
                f.setUpdatedby(approverId);
                f.setUpdatedAt(now);

                if (newStatus == 5) {
                    f.setApprovedby(approverId);
                    f.setApproveddate(now);
                }
                appFormRepo.save(f);
                updated++;
            }

            res.put("success", true);
            res.put("message", updated + " application(s) updated.");
            res.put("updated", updated);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    // -------- Disbursal (bulk) --------
    @LoginRequired
    @ResponseBody
    @PostMapping("/api/approver/applications/disburse")
    @Transactional
    public Map<String, Object> approverDisburse(@RequestBody Map<String, Object> body,
            HttpSession session) {
        Map<String, Object> res = new HashMap<>();

        Integer roleId = (Integer) session.getAttribute("roleId");
        Integer approverId = (Integer) session.getAttribute("userId");
        String approverName = (String) session.getAttribute("fullName");
        if (roleId == null || roleId != 4) {
            res.put("success", false);
            res.put("message", "Not authorised.");
            return res;
        }

        try {
            Object idsObj = body.get("ids");
            if (!(idsObj instanceof List<?> idList) || idList.isEmpty()) {
                throw new RuntimeException("No applications selected.");
            }

            LocalDateTime now = LocalDateTime.now();
            LocalDate today = LocalDate.now();
            int updated = 0;

            for (Object idObj : idList) {
                Integer appId = decId(String.valueOf(idObj));
                ApplicationForm f = appFormRepo.findById(appId).orElse(null);
                if (f == null)
                    continue;

            f.setStatusid(8); // Disbursed
            f.setDisbursaldate(today);
            f.setUpdatedby(approverId);
            f.setUpdatedAt(now);
            appFormRepo.save(f);
            updated++;
        }

            // Insert a disbursal record
            Disbursal d = new Disbursal();
            d.setDisbursalDate(today);
            d.setDisbursalCount(updated);
            d.setCreatedAt(now);
            d.setCreatedBy(approverName != null ? approverName : "approver");
            disbursalRepo.save(d);

            res.put("success", true);
            res.put("message", updated + " application(s) marked as disbursed.");
            res.put("updated", updated);
            res.put("disbursalCount", updated);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    // -------- Approver page route: single approve page --------

    @LoginRequired
    @GetMapping("/approver/approve/{id}")
    public String approverApprovePage(@PathVariable String id) {
        return "forward:/Workflow/Approver/approver_approve.html";
    }

    // -------- API: load one application (approver view) --------
    @LoginRequired
    @ResponseBody
    @GetMapping("/api/approver/application/{id}")
    public Map<String, Object> approverApplicationDetail(@PathVariable String id, HttpSession session) {
        Map<String, Object> res = new HashMap<>();

        Integer roleId = (Integer) session.getAttribute("roleId");
        if (roleId == null || roleId != 4) {
            res.put("success", false);
            res.put("message", "Not authorised.");
            return res;
        }

        Integer realId = decId(id);

        ApplicationForm f = appFormRepo.findById(realId).orElse(null);
        if (f == null) {
            res.put("success", false);
            res.put("message", "Application not found.");
            return res;
        }

        StatusMaster sm = f.getStatusid() != null
                ? statusRepo.findById(f.getStatusid()).orElse(null)
                : null;

        Map<String, Object> form = new HashMap<>();
        form.put("id", f.getId()); // plain — not a URL id
        form.put("appNo", f.getAppNo());
        form.put("year", f.getYear());
        form.put("firstName", f.getFirstName());
        form.put("middleName", f.getMiddleName());
        form.put("lastName", f.getLastName());
        form.put("fullName", f.getFullName());
        String plainAadhar;
        try {
            plainAadhar = CryptoUtil.dec(f.getAadhar());
        } catch (Exception e) {
            plainAadhar = f.getAadhar() != null ? f.getAadhar() : "";
        }
        form.put("aadhar", plainAadhar);
        form.put("mobile", f.getMobile());
        form.put("dob", f.getDob() != null
                ? f.getDob().format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"))
                : null);
        form.put("gender", f.getGender());
        form.put("address", f.getAddress());
        form.put("wardNo", f.getWardNo());
        form.put("wardName", f.getWardName());
        form.put("yearsInWard", f.getYearsInWard());
        form.put("achievementLevel", f.getAchievementLevel());
        form.put("sportType", f.getSportType());
        form.put("achievement", f.getAchievement());
        form.put("organisingAuthority", f.getOrganisingAuthority());
        form.put("ageGroup", f.getAgeGroup());
        form.put("trackSuitSize", f.getTrackSuitSize());
        form.put("bankName", f.getBankName());
        form.put("branch", f.getBranch());
        form.put("ifscCode", f.getIfscCode());
        form.put("accountName", f.getAccountName());
        form.put("accountNo", f.getAccountNo());
        form.put("associationName", f.getAssociationName());
        form.put("associationAddress", f.getAssociationAddress());
        form.put("associationContactNo", f.getAssociationContactNo());
        form.put("remark", f.getRemark());
        form.put("statusId", f.getStatusid());
        form.put("statusName", sm != null ? sm.getStatus() : "-");
        form.put("statusColor", sm != null ? sm.getStatusColor() : null);
        form.put("l1name", f.getL1name());
        form.put("l1date", f.getL1date() != null ? f.getL1date().toString() : null);
        form.put("isAssociation",
                "Association/Organization".equals(f.getOrganisingAuthority()));
        res.put("form", form);

        // Documents
        List<Map<String, Object>> docOut = new ArrayList<>();

        Integer appUserId = f.getUser() != null ? f.getUser().getId() : null;
        if (appUserId != null) {
            List<DocumentDetails> userDocs = docDetailRepo.findByUser_Id(appUserId);
            for (DocumentDetails d : userDocs) {
                DocumentMaster dm = d.getDocumentMaster();
                if (dm == null)
                    continue;
                Integer dmId = dm.getId();
                if (dmId == null || (dmId != 1 && dmId != 2))
                    continue;

                Map<String, Object> m = new HashMap<>();
                m.put("id", CryptoUtil.enc(String.valueOf(d.getId()))); // <-- encrypt doc row id
                m.put("docId", dmId);
                m.put("docName", dm.getDocName());
                m.put("filename", d.getFilename());
                m.put("filepath", d.getFilepath());
                String encPath = CryptoUtil.enc(d.getFilepath());
                m.put("viewUrl", "/document/view?path=" + java.net.URLEncoder.encode(encPath, java.nio.charset.StandardCharsets.UTF_8));
                m.put("documentVerified", d.getDocumentVerified() != null ? d.getDocumentVerified() : 0);
                docOut.add(m);
            }
        }

        List<DocumentDetails> docs = docDetailRepo.findByApplication_Id(realId); // <-- realId
        for (DocumentDetails d : docs) {
            DocumentMaster dm = d.getDocumentMaster();
            if (dm != null && dm.getId() != null && (dm.getId() == 1 || dm.getId() == 2)) {
                continue;
            }
            Map<String, Object> m = new HashMap<>();
            m.put("id", CryptoUtil.enc(String.valueOf(d.getId()))); // <-- encrypt doc row id
            m.put("docId", dm != null ? dm.getId() : null);
            m.put("docName", dm != null ? dm.getDocName() : "-");
            m.put("filename", d.getFilename());
            m.put("filepath", d.getFilepath());
            String encPath = CryptoUtil.enc(d.getFilepath());
            m.put("viewUrl", "/document/view?path=" + java.net.URLEncoder.encode(encPath, java.nio.charset.StandardCharsets.UTF_8));
            m.put("documentVerified", d.getDocumentVerified() != null ? d.getDocumentVerified() : 0);
            docOut.add(m);
        }

        res.put("documents", docOut);
        res.put("success", true);
        return res;
    }

    // -------- API: approver decision (approve / reject / sent_back) --------
    @LoginRequired
    @ResponseBody
    @PostMapping("/api/approver/application/{id}/decision")
    @Transactional
    public Map<String, Object> approverDecisionSingle(@PathVariable String id,
            @RequestBody Map<String, Object> body,
            HttpSession session) {
        Map<String, Object> res = new HashMap<>();

        Integer roleId = (Integer) session.getAttribute("roleId");
        Integer approverId = (Integer) session.getAttribute("userId");
        if (roleId == null || roleId != 4) {
            res.put("success", false);
            res.put("message", "Not authorised.");
            return res;
        }

        try {
            Integer realId = decId(id);

            String action = String.valueOf(body.getOrDefault("action", ""));
            String remark = body.get("remark") == null ? "" : String.valueOf(body.get("remark")).trim();

            int newStatus;
            switch (action) {
                case "approve" -> newStatus = 5;
                case "reject" -> newStatus = 6;
                case "sent_back" -> newStatus = 9;
                default -> throw new RuntimeException("Invalid action.");
            }

            if (remark.isEmpty()) {
                throw new RuntimeException("Remark is mandatory.");
            }

            ApplicationForm f = appFormRepo.findById(realId)
                    .orElseThrow(() -> new RuntimeException("Application not found."));

            Object dsObj = body.get("docStates");
            if (dsObj instanceof List<?> list) {
                List<DocumentDetails> docs = docDetailRepo.findByApplication_Id(realId);
                Map<Integer, DocumentDetails> docById = new HashMap<>();
                for (DocumentDetails d : docs)
                    docById.put(d.getId(), d);

                for (Object o : list) {
                    if (!(o instanceof Map<?, ?> row))
                        continue;
                    Object idObj = row.get("id");
                    Object vObj = row.get("verified");
                    if (idObj == null || vObj == null)
                        continue;
                    Integer docRowId = decId(String.valueOf(idObj)); // <-- decrypt doc row id
                    Integer verifiedVal = Integer.valueOf(String.valueOf(vObj));
                    DocumentDetails d = docById.get(docRowId);
                    if (d == null)
                        continue;
                    d.setDocumentVerified(verifiedVal == 1 ? 1 : 0);
                    d.setUpdatedAt(LocalDateTime.now());
                    d.setUpdatedBy(session.getAttribute("fullName") != null
                            ? String.valueOf(session.getAttribute("fullName"))
                            : "approver");
                    docDetailRepo.save(d);
                }
            }

            LocalDateTime now = LocalDateTime.now();
            f.setStatusid(newStatus);
            f.setRemark(remark);
            f.setUpdatedby(approverId);
            f.setUpdatedAt(now);
            if (newStatus == 5) {
                f.setApprovedby(approverId);
                f.setApproveddate(now);
            }
            appFormRepo.save(f);

            res.put("success", true);
            res.put("message", "Saved.");
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    // -------- API: approver existing remarks (dropdown) --------
    @LoginRequired
    @ResponseBody
    @GetMapping("/api/approver/remarks")
    public Map<String, Object> approverRemarks(HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        Integer roleId = (Integer) session.getAttribute("roleId");
        if (roleId == null || roleId != 4) {
            res.put("success", false);
            res.put("remarks", Collections.emptyList());
            return res;
        }
        res.put("success", true);
        res.put("remarks", appFormRepo.findDistinctRemarks());
        return res;
    }

    // -------- API: approver history (by name & aadhar) --------
    @LoginRequired
    @ResponseBody
    @GetMapping("/api/approver/application/{id}/history")
    public Map<String, Object> approverApplicationHistory(@PathVariable String id, HttpSession session) {
        Map<String, Object> res = new HashMap<>();

        Integer roleId = (Integer) session.getAttribute("roleId");
        if (roleId == null || roleId != 4) {
            res.put("success", false);
            res.put("message", "Not authorised.");
            return res;
        }
        Integer realId = decId(id);
        ApplicationForm current = appFormRepo.findById(realId).orElse(null);
        if (current == null) {
            res.put("success", false);
            res.put("message", "Application not found.");
            return res;
        }

        Map<Integer, String> statusNames = new HashMap<>();
        for (StatusMaster s : statusRepo.findAll()) {
            if (s.getIsActive() != null && s.getIsActive() == 1) {
                statusNames.put(s.getStatusId(), s.getStatus());
            }
        }

        List<ApplicationForm> byName = (current.getFullName() != null && !current.getFullName().isBlank())
                ? appFormRepo.findByFullNameIgnoreCaseOrderByIdDesc(current.getFullName().trim())
                : Collections.emptyList();

        List<ApplicationForm> byAadhar = (current.getAadhar() != null && !current.getAadhar().isBlank())
                ? appFormRepo.findByAadharOrderByIdDesc(current.getAadhar().trim())
                : Collections.emptyList();

        res.put("success", true);
        res.put("searchName", current.getFullName());
        String plainSearchAadhar;
        try {
            plainSearchAadhar = CryptoUtil.dec(current.getAadhar());
        } catch (Exception e) {
            plainSearchAadhar = current.getAadhar() != null ? current.getAadhar() : "";
        }
        res.put("searchAadhar", plainSearchAadhar);
        res.put("byName", toHistoryRows(byName, current.getId(), statusNames));
        res.put("byAadhar", toHistoryRows(byAadhar, current.getId(), statusNames));
        return res;
    }

    @LoginRequired
    @GetMapping("/approver/view/{id}")
    public String approverViewPage(@PathVariable String id) {
        return "forward:/Workflow/Approver/approver_view.html";
    }

    @LoginRequired
    @ResponseBody
    @GetMapping("/api/approver/dashboard")
    public Map<String, Object> approverDashboardData(@RequestParam(defaultValue = "") String year,
            HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        List<Map<String, Object>> rows = new ArrayList<>();
        res.put("years", Collections.emptyList());
        res.put("sports", Collections.emptyList());
        res.put("rows", rows);

        Integer roleId = (Integer) session.getAttribute("roleId");
        if (roleId == null || roleId != 4) {
            return res;
        }

        for (Object[] r : appFormRepo.dashboardCounts(year)) {
            Map<String, Object> m = new HashMap<>();
            m.put("sport", r[0]);
            m.put("statusId", r[1]);
            m.put("count", r[2]);
            rows.add(m);
        }
        res.put("years", paramRepo.findActiveValues("Year"));
        res.put("sports", paramRepo.findActiveValues("Game"));
        return res;
    }

    @LoginRequired
    @GetMapping("/document/view")
    public ResponseEntity<Resource> viewDocument(@RequestParam("path") String encryptedPath,
                                                HttpSession session) {

        Integer roleId = (Integer) session.getAttribute("roleId");
        if (roleId == null || (roleId != 3 && roleId != 4)) {
            return ResponseEntity.status(403).build();
        }

        try {
            String relative = CryptoUtil.dec(encryptedPath);

            Path filePath = Paths.get(uploadBaseDir, relative).normalize();
            Resource resource = new FileSystemResource(filePath);

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            String contentType = Files.probeContentType(filePath);
            if (contentType == null) contentType = "application/octet-stream";

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + filePath.getFileName() + "\"")
                    .header(HttpHeaders.CACHE_CONTROL, "no-store")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ------------------- APPROVER REGION END -------------------------------

}