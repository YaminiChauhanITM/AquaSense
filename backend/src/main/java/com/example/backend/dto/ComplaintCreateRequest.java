package com.example.backend.dto;

import com.example.backend.enums.ComplaintCategory;
import com.example.backend.enums.ComplaintPriority;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ComplaintCreateRequest {

    @NotBlank
    @Size(max = 150)
    private String name;

    @NotBlank
    @Size(max = 255)
    private String address;

    @NotBlank
    @Size(max = 100)
    private String zone;

    @NotBlank
    @Size(max = 100)
    private String complaintType;

    @NotBlank
    @Size(max = 30)
    private String phoneNumber;

    @NotBlank
    @Email
    @Size(max = 150)
    private String emailAddress;

    @Size(max = 5000)
    private String description;

    private ComplaintCategory category;

    @Size(max = 255)
    private String location;

    private ComplaintPriority priority;

    @Size(max = 20)
    private String severity;

    @Min(0)
    private Integer affectedHouseholds;

    @Min(0)
    private Integer issueDurationHours;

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
    public ComplaintPriority getPriority() { return priority; }
    public void setPriority(ComplaintPriority priority) { this.priority = priority; }
    public String getSeverity(){return severity;} public void setSeverity(String severity){this.severity=severity;}
    public Integer getAffectedHouseholds(){return affectedHouseholds;} public void setAffectedHouseholds(Integer affectedHouseholds){this.affectedHouseholds=affectedHouseholds;}
    public Integer getIssueDurationHours(){return issueDurationHours;} public void setIssueDurationHours(Integer issueDurationHours){this.issueDurationHours=issueDurationHours;}
}
