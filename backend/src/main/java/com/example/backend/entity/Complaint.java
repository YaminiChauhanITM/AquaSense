package com.example.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "complaints", indexes = {
        @Index(name = "idx_complaint_ticket_id", columnList = "ticket_id", unique = true),
        @Index(name = "idx_complaint_status", columnList = "status"),
        @Index(name = "idx_complaint_priority", columnList = "priority"),
        @Index(name = "idx_complaint_created_at", columnList = "created_at")
})
public class Complaint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String zone;

    @Column(nullable = false)
    private String complaintType;

    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private String emailAddress;

    @Column(name = "ticket_id", unique = true, length = 30)
    private String ticketId;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private com.example.backend.enums.ComplaintCategory category;

    @Column(length = 255)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private com.example.backend.enums.ComplaintStatus status = com.example.backend.enums.ComplaintStatus.SUBMITTED;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private com.example.backend.enums.ComplaintPriority priority = com.example.backend.enums.ComplaintPriority.MEDIUM;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitted_by_id")
    private User submittedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_officer_id")
    private User assignedOfficer;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "investigation_notes", columnDefinition = "TEXT")
    private String investigationNotes;

    @Column(name = "resolution_details", columnDefinition = "TEXT")
    private String resolutionDetails;

    @Column(name = "resolution_evidence", length = 500)
    private String resolutionEvidence;

    @Column(name = "severity", length = 20)
    private String severity;

    @Column(name = "affected_households")
    private Integer affectedHouseholds;

    @Column(name = "issue_duration_hours")
    private Integer issueDurationHours;

    @Column(name = "priority_reasons", columnDefinition = "TEXT")
    private String priorityReasons;

    @Column(name = "sla_deadline")
    private LocalDateTime slaDeadline;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public String getComplaintType() {
        return complaintType;
    }

    public void setComplaintType(String complaintType) {
        this.complaintType = complaintType;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public com.example.backend.enums.ComplaintCategory getCategory() {
        return category;
    }

    public void setCategory(com.example.backend.enums.ComplaintCategory category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public com.example.backend.enums.ComplaintStatus getStatus() {
        return status;
    }

    public void setStatus(com.example.backend.enums.ComplaintStatus status) {
        this.status = status;
    }

    public com.example.backend.enums.ComplaintPriority getPriority() {
        return priority;
    }

    public void setPriority(com.example.backend.enums.ComplaintPriority priority) {
        this.priority = priority;
    }

    public User getSubmittedBy() {
        return submittedBy;
    }

    public void setSubmittedBy(User submittedBy) {
        this.submittedBy = submittedBy;
    }

    public User getAssignedOfficer() {
        return assignedOfficer;
    }

    public void setAssignedOfficer(User assignedOfficer) {
        this.assignedOfficer = assignedOfficer;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getInvestigationNotes(){return investigationNotes;}
    public void setInvestigationNotes(String investigationNotes){this.investigationNotes=investigationNotes;}
    public String getResolutionDetails(){return resolutionDetails;}
    public void setResolutionDetails(String resolutionDetails){this.resolutionDetails=resolutionDetails;}
    public String getResolutionEvidence(){return resolutionEvidence;}
    public void setResolutionEvidence(String resolutionEvidence){this.resolutionEvidence=resolutionEvidence;}
    public String getSeverity(){return severity;}
    public void setSeverity(String severity){this.severity=severity;}
    public Integer getAffectedHouseholds(){return affectedHouseholds;}
    public void setAffectedHouseholds(Integer affectedHouseholds){this.affectedHouseholds=affectedHouseholds;}
    public Integer getIssueDurationHours(){return issueDurationHours;}
    public void setIssueDurationHours(Integer issueDurationHours){this.issueDurationHours=issueDurationHours;}
    public String getPriorityReasons(){return priorityReasons;}
    public void setPriorityReasons(String priorityReasons){this.priorityReasons=priorityReasons;}
    public LocalDateTime getSlaDeadline(){return slaDeadline;}
    public void setSlaDeadline(LocalDateTime slaDeadline){this.slaDeadline=slaDeadline;}
}
