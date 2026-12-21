package com.example.backend.controller;

import com.example.backend.dto.ComplaintCreateRequest;
import com.example.backend.dto.ComplaintResponse;
import com.example.backend.dto.StatusHistoryResponse;
import com.example.backend.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import com.example.backend.enums.ComplaintCategory;
import com.example.backend.enums.ComplaintStatus;
import com.example.backend.enums.ComplaintPriority;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping("/add")
    public ComplaintResponse createComplaint(@Valid @RequestBody ComplaintCreateRequest request,
                                             Authentication authentication) {
        return complaintService.createComplaint(request,
                authentication == null ? null : authentication.getName());
    }

    @GetMapping("/getAll")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ComplaintResponse> getAllComplaints() {
        return complaintService.getAllComplaints();
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<ComplaintResponse> searchComplaints(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return complaintService.searchComplaints(pageable);
    }

    @GetMapping("/my")
    public java.util.List<ComplaintResponse> myComplaints(Authentication authentication) {
        return complaintService.getMyComplaints(authentication.getName());
    }

    @GetMapping("/my/{id}/history")
    public java.util.List<StatusHistoryResponse> myHistory(@PathVariable Long id, Authentication authentication) {
        ComplaintResponse complaint = complaintService.getComplaintById(id);
        if (complaint == null) throw new IllegalArgumentException("Complaint not found");
        // Ownership is enforced below by querying personal complaints.
        boolean owned = complaintService.getMyComplaints(authentication.getName()).stream()
                .anyMatch(item -> item.getId().equals(id));
        if (!owned) throw new org.springframework.security.access.AccessDeniedException("Access denied");
        return complaintService.history(id);
    }

    @PostMapping("/my/{id}/feedback")
    public ResponseEntity<Void> feedback(@PathVariable Long id,
                                         @RequestBody com.example.backend.dto.ComplaintWorkflowDtos.FeedbackRequest request,
                                         Authentication authentication) {
        complaintService.submitFeedback(id, request.getRating(), request.getComments(), authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/my/{id}/reopen")
    public ComplaintResponse reopen(@PathVariable Long id,
                                    @RequestBody(required=false) java.util.Map<String,String> body,
                                    Authentication authentication) {
        String remarks = body == null ? "Reopened by citizen" : body.getOrDefault("remarks","Reopened by citizen");
        return complaintService.reopen(id, remarks, authentication.getName());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','WATER_OFFICER') or @complaintAccess.canView(#id, authentication)")
    public ComplaintResponse getComplaintById(@PathVariable Long id) {
        return complaintService.getComplaintById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ComplaintResponse updateComplaint(@PathVariable Long id,
                                             @Valid @RequestBody ComplaintCreateRequest request) {
        return complaintService.updateComplaint(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteComplaint(@PathVariable Long id) {
        complaintService.deleteComplaint(id);
    }
}
