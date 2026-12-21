package com.example.backend.security;

import com.example.backend.entity.Complaint;
import com.example.backend.repository.ComplaintRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("complaintAccess")
public class ComplaintAccess {
    private final ComplaintRepository complaints;

    public ComplaintAccess(ComplaintRepository complaints) {
        this.complaints = complaints;
    }

    public boolean canView(Long complaintId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) return false;
        Complaint complaint = complaints.findById(complaintId).orElse(null);
        if (complaint == null) return false;
        if (complaint.getSubmittedBy() != null
                && complaint.getSubmittedBy().getUsername().equals(authentication.getName())) return true;
        return complaint.getAssignedOfficer() != null
                && complaint.getAssignedOfficer().getUsername().equals(authentication.getName());
    }
}
