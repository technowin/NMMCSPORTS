package com.example.sportsscheme.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "increment_master")
public class IncrementMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "incrementFieldName", nullable = false, unique = true, length = 50)
    private String incrementFieldName;

    @Column(name = "incrementFieldNumber", columnDefinition = "LONGTEXT")
    private String incrementFieldNumber;

    @Column(name = "incrementFieldBy", nullable = false)
    private Integer incrementFieldBy = 1;

    @Column(name = "is_active", nullable = false)
    private Integer isActive = 1;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", columnDefinition = "LONGTEXT")
    private String createdBy;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", columnDefinition = "LONGTEXT")
    private String updatedBy;

    // getters/setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getIncrementFieldName() { return incrementFieldName; }
    public void setIncrementFieldName(String incrementFieldName) { this.incrementFieldName = incrementFieldName; }
    public String getIncrementFieldNumber() { return incrementFieldNumber; }
    public void setIncrementFieldNumber(String incrementFieldNumber) { this.incrementFieldNumber = incrementFieldNumber; }
    public Integer getIncrementFieldBy() { return incrementFieldBy; }
    public void setIncrementFieldBy(Integer incrementFieldBy) { this.incrementFieldBy = incrementFieldBy; }
    public Integer getIsActive() { return isActive; }
    public void setIsActive(Integer isActive) { this.isActive = isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
}