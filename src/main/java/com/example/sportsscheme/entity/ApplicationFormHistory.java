
package com.example.sportsscheme.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "application_form_history")
public class ApplicationFormHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Integer historyId;

    @Column(name = "application_form_id")
    private Integer applicationFormId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    private String year;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "middle_name")
    private String middleName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "full_name")
    private String fullName;

    private String aadhar;
    private String mobile;
    private LocalDate dob;
    private String gender;

    @Column(columnDefinition = "LONGTEXT")
    private String address;

    @Column(name = "ward_no")
    private String wardNo;

    @Column(name = "ward_name")
    private String wardName;

    @Column(name = "years_in_ward")
    private Integer yearsInWard;

    @Column(name = "achievement_level")
    private String achievementLevel;

    @Column(name = "sport_type")
    private String sportType;

    private String achievement;

    @Column(name = "organising_authority")
    private String organisingAuthority;

    @Column(name = "age_group")
    private String ageGroup;

    @Column(name = "track_suit_size")
    private String trackSuitSize;

    @Column(name = "bank_name")
    private String bankName;

    @Column(name = "branch", length = 150)
    private String branch;

    @Column(name = "ifsc_code")
    private String ifscCode;

    @Column(name = "account_name")
    private String accountName;

    @Column(name = "account_no")
    private String accountNo;

    @Column(name = "app_no", length = 50)
    private String appNo;

    @Column(columnDefinition = "TEXT")
    private String remark;

    @Column(name = "statusid")
    private Integer statusid;

    @Column(name = "association_name", length = 255)
    private String associationName;

    @Column(name = "association_address", columnDefinition = "TEXT")
    private String associationAddress;

    @Column(name = "association_contact_no", length = 15)
    private String associationContactNo;

    @Column(name = "confirm_account_no", length = 30)
    private String confirmAccountNo;

    @Column(name = "createdby")
    private Integer createdby;

    @Column(name = "updatedby")
    private Integer updatedby;

    @Column(name = "l1name", length = 150)
    private String l1name;

    @Column(name = "l1date")
    private LocalDateTime l1date;

    @Column(name = "approveddate")
    private LocalDateTime approveddate;

    @Column(name = "approvedby")
    private Integer approvedby;

    @Column(name = "disbursaldate")
    private LocalDate disbursaldate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "declaration_accepted", nullable = false)
    private Boolean declarationAccepted = false;

    // History-specific columns

    @Column(name = "action_type", length = 50)
    private String actionType;

    @Column(name = "action_by")
    private Integer actionBy;

    @Column(name = "action_date")
    private LocalDateTime actionDate;

    // Getters and Setters

    public Integer getHistoryId() {
        return historyId;
    }

    public void setHistoryId(Integer historyId) {
        this.historyId = historyId;
    }

    public Integer getApplicationFormId() {
        return applicationFormId;
    }

    public void setApplicationFormId(Integer applicationFormId) {
        this.applicationFormId = applicationFormId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getAadhar() { return aadhar; }
    public void setAadhar(String aadhar) { this.aadhar = aadhar; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getWardNo() { return wardNo; }
    public void setWardNo(String wardNo) { this.wardNo = wardNo; }

    public String getWardName() { return wardName; }
    public void setWardName(String wardName) { this.wardName = wardName; }

    public Integer getYearsInWard() { return yearsInWard; }
    public void setYearsInWard(Integer yearsInWard) { this.yearsInWard = yearsInWard; }

    public String getAchievementLevel() { return achievementLevel; }
    public void setAchievementLevel(String achievementLevel) { this.achievementLevel = achievementLevel; }

    public String getSportType() { return sportType; }
    public void setSportType(String sportType) { this.sportType = sportType; }

    public String getAchievement() { return achievement; }
    public void setAchievement(String achievement) { this.achievement = achievement; }

    public String getOrganisingAuthority() { return organisingAuthority; }
    public void setOrganisingAuthority(String organisingAuthority) { this.organisingAuthority = organisingAuthority; }

    public String getAgeGroup() { return ageGroup; }
    public void setAgeGroup(String ageGroup) { this.ageGroup = ageGroup; }

    public String getTrackSuitSize() { return trackSuitSize; }
    public void setTrackSuitSize(String trackSuitSize) { this.trackSuitSize = trackSuitSize; }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }    

    public String getIfscCode() { return ifscCode; }
    public void setIfscCode(String ifscCode) { this.ifscCode = ifscCode; }

    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }

    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }

    public String getAppNo() { return appNo; }
    public void setAppNo(String appNo) { this.appNo = appNo; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public Integer getStatusid() { return statusid; }
    public void setStatusid(Integer statusid) { this.statusid = statusid; }

    public String getAssociationName() { return associationName; }
    public void setAssociationName(String associationName) { this.associationName = associationName; }

    public String getAssociationAddress() { return associationAddress; }
    public void setAssociationAddress(String associationAddress) { this.associationAddress = associationAddress; }

    public String getAssociationContactNo() { return associationContactNo; }
    public void setAssociationContactNo(String associationContactNo) { this.associationContactNo = associationContactNo; }

    public String getConfirmAccountNo() { return confirmAccountNo; }
    public void setConfirmAccountNo(String confirmAccountNo) { this.confirmAccountNo = confirmAccountNo; }

    public Integer getCreatedby() { return createdby; }
    public void setCreatedby(Integer createdby) { this.createdby = createdby; }

    public Integer getUpdatedby() { return updatedby; }
    public void setUpdatedby(Integer updatedby) { this.updatedby = updatedby; }

    public String getL1name() { return l1name; }
    public void setL1name(String l1name) { this.l1name = l1name; }

    public LocalDateTime getL1date() { return l1date; }
    public void setL1date(LocalDateTime l1date) { this.l1date = l1date; }

    public LocalDateTime getApproveddate() { return approveddate; }
    public void setApproveddate(LocalDateTime approveddate) { this.approveddate = approveddate; }

    public Integer getApprovedby() { return approvedby; }
    public void setApprovedby(Integer approvedby) { this.approvedby = approvedby; }

    public LocalDate getDisbursaldate() {
        return disbursaldate;
    }

    public void setDisbursaldate(LocalDate disbursaldate) {
        this.disbursaldate = disbursaldate;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Boolean getDeclarationAccepted() { return declarationAccepted; }
    public void setDeclarationAccepted(Boolean declarationAccepted) { this.declarationAccepted = declarationAccepted; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public Integer getActionBy() { return actionBy; }
    public void setActionBy(Integer actionBy) { this.actionBy = actionBy; }

    public LocalDateTime getActionDate() { return actionDate; }
    public void setActionDate(LocalDateTime actionDate) { this.actionDate = actionDate; }
}
