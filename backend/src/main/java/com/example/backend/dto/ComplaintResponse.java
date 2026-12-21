package com.example.backend.dto;

import com.example.backend.enums.ComplaintCategory;
import com.example.backend.enums.ComplaintPriority;
import com.example.backend.enums.ComplaintStatus;
import java.time.LocalDateTime;

public class ComplaintResponse {
    private Long id;
    private String ticketId;
    private String name;
    private String address;
    private String zone;
    private String complaintType;
    private String phoneNumber;
    private String emailAddress;
    private String description;
    private ComplaintCategory category;
    private String location;
    private ComplaintStatus status;
    private ComplaintPriority priority;
    private Long assignedOfficerId;
    private LocalDateTime resolvedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String investigationNotes;
    private String resolutionDetails;
    private String resolutionEvidence;
    private String severity;
    private Integer affectedHouseholds;
    private Integer issueDurationHours;
    private String priorityReasons;
    private java.time.LocalDateTime slaDeadline;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTicketId() { return ticketId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }
    public String getComplaintType() { return complaintType; }
    public void setComplaintType(String complaintType) { this.complaintType = complaintType; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getEmailAddress() { return emailAddress; }
    public void setEmailAddress(String emailAddress) { this.emailAddress = emailAddress; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public ComplaintCategory getCategory() { return category; }
    public void setCategory(ComplaintCategory category) { this.category = category; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public ComplaintStatus getStatus() { return status; }
    public void setStatus(ComplaintStatus status) { this.status = status; }
    public ComplaintPriority getPriority() { return priority; }
    public void setPriority(ComplaintPriority priority) { this.priority = priority; }
    public Long getAssignedOfficerId() { return assignedOfficerId; }
    public void setAssignedOfficerId(Long assignedOfficerId) { this.assignedOfficerId = assignedOfficerId; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getInvestigationNotes(){return investigationNotes;}
    public void setInvestigationNotes(String investigationNotes){this.investigationNotes=investigationNotes;}
    public String getResolutionDetails(){return resolutionDetails;}
    public void setResolutionDetails(String resolutionDetails){this.resolutionDetails=resolutionDetails;}
    public String getResolutionEvidence(){return resolutionEvidence;}
    public void setResolutionEvidence(String resolutionEvidence){this.resolutionEvidence=resolutionEvidence;}
    public String getSeverity(){return severity;} public void setSeverity(String severity){this.severity=severity;}
    public Integer getAffectedHouseholds(){return affectedHouseholds;} public void setAffectedHouseholds(Integer affectedHouseholds){this.affectedHouseholds=affectedHouseholds;}
    public Integer getIssueDurationHours(){return issueDurationHours;} public void setIssueDurationHours(Integer issueDurationHours){this.issueDurationHours=issueDurationHours;}
    public String getPriorityReasons(){return priorityReasons;} public void setPriorityReasons(String priorityReasons){this.priorityReasons=priorityReasons;}
    public java.time.LocalDateTime getSlaDeadline(){return slaDeadline;} public void setSlaDeadline(java.time.LocalDateTime slaDeadline){this.slaDeadline=slaDeadline;}
}
