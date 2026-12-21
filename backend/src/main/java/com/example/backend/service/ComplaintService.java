package com.example.backend.service;

import com.example.backend.dto.ComplaintCreateRequest;
import com.example.backend.dto.ComplaintResponse;
import com.example.backend.dto.StatusHistoryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ComplaintService {
    ComplaintResponse createComplaint(ComplaintCreateRequest request);
    ComplaintResponse createComplaint(ComplaintCreateRequest request, String username);
    List<ComplaintResponse> getAllComplaints();
    ComplaintResponse getComplaintById(Long id);
    ComplaintResponse updateComplaint(Long id, ComplaintCreateRequest request);
    void deleteComplaint(Long id);
    Page<ComplaintResponse> searchComplaints(Pageable pageable);
    ComplaintResponse assign(Long complaintId, Long officerId, com.example.backend.enums.ComplaintPriority priority, String remarks, String actor);
    ComplaintResponse transition(Long complaintId, com.example.backend.enums.ComplaintStatus status, String remarks, String actor);
    ComplaintResponse updateInvestigation(Long complaintId, String notes, com.example.backend.enums.ComplaintStatus status, String remarks, String actor);
    ComplaintResponse resolve(Long complaintId, String details, String evidence, String remarks, String actor);
    ComplaintResponse reopen(Long complaintId, String remarks, String actor);
    java.util.List<StatusHistoryResponse> history(Long complaintId);
    java.util.List<ComplaintResponse> getMyComplaints(String username);
    void submitFeedback(Long complaintId, Integer rating, String comments, String username);
    java.util.List<ComplaintResponse> getAssignedComplaints(String username);
}
