package com.example.backend.mapper;

import com.example.backend.dto.ComplaintCreateRequest;
import com.example.backend.dto.ComplaintResponse;
import com.example.backend.entity.Complaint;
import com.example.backend.enums.ComplaintCategory;
import com.example.backend.enums.ComplaintPriority;
import com.example.backend.enums.ComplaintStatus;
import java.util.Locale;

public final class ComplaintMapper {

    private ComplaintMapper() {
    }

    public static Complaint toEntity(ComplaintCreateRequest request) {
        Complaint complaint = new Complaint();
        complaint.setName(request.getName());
        complaint.setAddress(request.getAddress());
        complaint.setZone(request.getZone());
        complaint.setComplaintType(request.getComplaintType());
        complaint.setPhoneNumber(request.getPhoneNumber());
        complaint.setEmailAddress(request.getEmailAddress());
        complaint.setDescription(request.getDescription() != null ? request.getDescription() : request.getComplaintType());
        complaint.setLocation(request.getLocation() != null ? request.getLocation() : request.getAddress());
        complaint.setCategory(request.getCategory() != null
                ? request.getCategory()
                : categoryFromComplaintType(request.getComplaintType()));
        complaint.setPriority(request.getPriority() != null ? request.getPriority() : ComplaintPriority.MEDIUM);
        complaint.setSeverity(request.getSeverity());
        complaint.setAffectedHouseholds(request.getAffectedHouseholds());
        complaint.setIssueDurationHours(request.getIssueDurationHours());
        complaint.setStatus(ComplaintStatus.SUBMITTED);
        return complaint;
    }

    private static ComplaintCategory categoryFromComplaintType(String complaintType) {
        String normalized = complaintType == null ? "" : complaintType.toLowerCase(Locale.ROOT);
        if (normalized.contains("leak")) return ComplaintCategory.WATER_LEAKAGE;
        if (normalized.contains("contamin")) return ComplaintCategory.WATER_CONTAMINATION;
        if (normalized.contains("dirty")) return ComplaintCategory.DIRTY_WATER;
        if (normalized.contains("pressure")) return ComplaintCategory.LOW_WATER_PRESSURE;
        if (normalized.contains("no water") || normalized.contains("supply")) return ComplaintCategory.NO_WATER_SUPPLY;
        if (normalized.contains("pipe")) return ComplaintCategory.PIPE_DAMAGE;
        if (normalized.contains("meter")) return ComplaintCategory.METER_ISSUE;
        return ComplaintCategory.OTHER;
    }

    public static ComplaintResponse toResponse(Complaint complaint) {
        ComplaintResponse response = new ComplaintResponse();
        response.setId(complaint.getId());
        response.setTicketId(complaint.getTicketId());
        response.setName(complaint.getName());
        response.setAddress(complaint.getAddress());
        response.setZone(complaint.getZone());
        response.setComplaintType(complaint.getComplaintType());
        response.setPhoneNumber(complaint.getPhoneNumber());
        response.setEmailAddress(complaint.getEmailAddress());
        response.setDescription(complaint.getDescription());
        response.setCategory(complaint.getCategory());
        response.setLocation(complaint.getLocation());
        response.setStatus(complaint.getStatus());
        response.setPriority(complaint.getPriority());
        response.setAssignedOfficerId(complaint.getAssignedOfficer() != null ? complaint.getAssignedOfficer().getId() : null);
        response.setResolvedAt(complaint.getResolvedAt());
        response.setCreatedAt(complaint.getCreatedAt());
        response.setUpdatedAt(complaint.getUpdatedAt());
        response.setInvestigationNotes(complaint.getInvestigationNotes());
        response.setResolutionDetails(complaint.getResolutionDetails());
        response.setResolutionEvidence(complaint.getResolutionEvidence());
        response.setSeverity(complaint.getSeverity());
        response.setAffectedHouseholds(complaint.getAffectedHouseholds());
        response.setIssueDurationHours(complaint.getIssueDurationHours());
        response.setPriorityReasons(complaint.getPriorityReasons());
        response.setSlaDeadline(complaint.getSlaDeadline());
        return response;
    }
}
