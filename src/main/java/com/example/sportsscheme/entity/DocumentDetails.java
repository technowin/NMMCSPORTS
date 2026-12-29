package com.example.sportsscheme.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "document_details")
public class DocumentDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "filename", nullable = false)
    private String filename;

    @Column(name = "filepath", nullable = false)
    private String filepath;

    @Column(name = "document_verified")
    private Integer documentVerified;    

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "username", length = 150)
    private String username;

    @Column(name = "year", length = 50)
    private String year;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doc_id", nullable = false)
    private DocumentMaster documentMaster;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = true)
    private ApplicationForm application;

    // getters and setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    public String getFilepath() { return filepath; }
    public void setFilepath(String filepath) { this.filepath = filepath; }
    public Integer getDocumentVerified() { return documentVerified; }
    public void setDocumentVerified(Integer documentVerified) { this.documentVerified = documentVerified; }    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
    public DocumentMaster getDocumentMaster() { return documentMaster; }
    public void setDocumentMaster(DocumentMaster documentMaster) { this.documentMaster = documentMaster; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public ApplicationForm getApplication() { return application; }
    public void setApplication(ApplicationForm application) { this.application = application; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }
}