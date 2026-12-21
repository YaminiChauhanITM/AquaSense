package com.example.backend.service.impl;

import com.example.backend.dto.ComplaintCreateRequest;
import com.example.backend.dto.ComplaintResponse;
import com.example.backend.entity.Complaint;
import com.example.backend.entity.ComplaintStatusHistory;
import com.example.backend.enums.ComplaintStatus;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.mapper.ComplaintMapper;
import com.example.backend.repository.ComplaintRepository;
import com.example.backend.repository.ComplaintStatusHistoryRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.dto.StatusHistoryResponse;
import com.example.backend.enums.ComplaintPriority;
import com.example.backend.enums.ComplaintStatus;
import com.example.backend.entity.User;
import com.example.backend.entity.ComplaintFeedback;
import com.example.backend.repository.ComplaintFeedbackRepository;
import com.example.backend.service.PriorityEngine;
import com.example.backend.service.SlaService;
import com.example.backend.service.NotificationService;
import com.example.backend.service.ComplaintService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.time.LocalDateTime;

@Service
@Transactional
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final ComplaintStatusHistoryRepository statusHistoryRepository;
    private final UserRepository userRepository;
    private final ComplaintFeedbackRepository feedbackRepository;
    private final PriorityEngine priorityEngine;
    private final SlaService slaService;
    private final NotificationService notificationService;

    public ComplaintServiceImpl(ComplaintRepository complaintRepository,
                                ComplaintStatusHistoryRepository statusHistoryRepository,
                                UserRepository userRepository,
                                ComplaintFeedbackRepository feedbackRepository,
                                PriorityEngine priorityEngine,
                                SlaService slaService,
                                NotificationService notificationService) {
        this.complaintRepository = complaintRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.userRepository = userRepository;
        this.feedbackRepository = feedbackRepository;
        this.priorityEngine = priorityEngine;
        this.slaService = slaService;
        this.notificationService = notificationService;
    }

    @Override
    public ComplaintResponse createComplaint(ComplaintCreateRequest request) {
        return createComplaint(request, null);
    }

    @Override
    public ComplaintResponse createComplaint(ComplaintCreateRequest request, String username) {
        Complaint complaint = ComplaintMapper.toEntity(request);
        if (username != null) userRepository.findByUsername(username).ifPresent(complaint::setSubmittedBy);
        long repeatCount = complaintRepository.findAll().stream()
                .filter(existing -> existing.getZone()!=null && existing.getZone().equalsIgnoreCase(request.getZone()))
                .count();
        var priorityResult = priorityEngine.calculate(request, repeatCount);
        complaint.setPriority(priorityResult.getPriority());
        complaint.setPriorityReasons(String.join("; ", priorityResult.getReasons()));
        Complaint saved = complaintRepository.saveAndFlush(complaint);
        saved.setTicketId(String.format("AQ-%08d", saved.getId()));
        slaService.applyPolicy(saved);
        saved = complaintRepository.save(saved);

        ComplaintStatusHistory history = new ComplaintStatusHistory();
        history.setComplaint(saved);
        history.setPreviousStatus(null);
        history.setNewStatus(ComplaintStatus.SUBMITTED);
        history.setRemarks("Complaint submitted");
        statusHistoryRepository.save(history);
        if(saved.getSubmittedBy()!=null)notificationService.create(saved.getSubmittedBy(),"Complaint submitted",
                "Your complaint "+saved.getTicketId()+" was submitted successfully.");
        return ComplaintMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getAllComplaints() {
        return complaintRepository.findAll().stream()
                .map(ComplaintMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintById(Long id) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + id));
        return ComplaintMapper.toResponse(complaint);
    }

    @Override
    public ComplaintResponse updateComplaint(Long id, ComplaintCreateRequest request) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + id));
        complaint.setName(request.getName());
        complaint.setAddress(request.getAddress());
        complaint.setZone(request.getZone());
        complaint.setComplaintType(request.getComplaintType());
        complaint.setPhoneNumber(request.getPhoneNumber());
        complaint.setEmailAddress(request.getEmailAddress());
        if (request.getDescription() != null) complaint.setDescription(request.getDescription());
        if (request.getCategory() != null) complaint.setCategory(request.getCategory());
        if (request.getLocation() != null) complaint.setLocation(request.getLocation());
        if (request.getPriority() != null) complaint.setPriority(request.getPriority());
        return ComplaintMapper.toResponse(complaintRepository.save(complaint));
    }

    @Override
    public void deleteComplaint(Long id) {
        if (!complaintRepository.existsById(id)) {
            throw new ResourceNotFoundException("Complaint not found with id: " + id);
        }
        complaintRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComplaintResponse> searchComplaints(Pageable pageable) {
        return complaintRepository.findAll(pageable).map(ComplaintMapper::toResponse);
    }

    @Override
    public ComplaintResponse assign(Long complaintId, Long officerId, ComplaintPriority priority,
                                    String remarks, String actor) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));
        User officer = userRepository.findById(officerId)
                .orElseThrow(() -> new ResourceNotFoundException("Officer not found with id: " + officerId));
        if (officer.getRole() != com.example.backend.enums.Role.WATER_OFFICER) {
            throw new IllegalArgumentException("Assigned user must be a WATER_OFFICER");
        }
        if (complaint.getStatus() != ComplaintStatus.SUBMITTED
                && complaint.getStatus() != ComplaintStatus.UNDER_REVIEW
                && complaint.getStatus() != ComplaintStatus.ACCEPTED) {
            throw new IllegalArgumentException("Complaint cannot be assigned from status " + complaint.getStatus());
        }
        complaint.setAssignedOfficer(officer);
        if (priority != null) complaint.setPriority(priority);
        ComplaintStatus previous = complaint.getStatus();
        complaint.setStatus(ComplaintStatus.ASSIGNED);
        Complaint saved = complaintRepository.save(complaint);
        recordHistory(saved, previous, ComplaintStatus.ASSIGNED, remarks, actor);
        notificationService.create(officer,"Complaint assigned",
                "Complaint "+saved.getTicketId()+" was assigned to you.");
        return ComplaintMapper.toResponse(saved);
    }

    @Override
    public ComplaintResponse transition(Long complaintId, ComplaintStatus status, String remarks, String actor) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));
        ensureAuthorizedOfficerAction(complaint, actor);
        validateTransition(complaint.getStatus(), status);
        ComplaintStatus previous = complaint.getStatus();
        complaint.setStatus(status);
        if (status == ComplaintStatus.RESOLVED) complaint.setResolvedAt(LocalDateTime.now());
        Complaint saved = complaintRepository.save(complaint);
        recordHistory(saved, previous, status, remarks, actor);
        return ComplaintMapper.toResponse(saved);
    }

    @Override
    public ComplaintResponse updateInvestigation(Long complaintId, String notes, ComplaintStatus status,
                                                 String remarks, String actor) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));
        ensureAuthorizedOfficerAction(complaint, actor);
        complaint.setInvestigationNotes(notes);
        ComplaintStatus target = status == null ? ComplaintStatus.IN_PROGRESS : status;
        return transition(complaintId, target, remarks, actor);
    }

    @Override
    public ComplaintResponse resolve(Long complaintId, String details, String evidence, String remarks, String actor) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));
        ensureAuthorizedOfficerAction(complaint, actor);
        complaint.setResolutionDetails(details);
        complaint.setResolutionEvidence(evidence);
        complaintRepository.save(complaint);
        return transition(complaintId, ComplaintStatus.RESOLVED, remarks, actor);
    }

    @Override
    public ComplaintResponse reopen(Long complaintId, String remarks, String actor) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));
        if (complaint.getSubmittedBy() == null || !complaint.getSubmittedBy().getUsername().equals(actor)) {
            throw new org.springframework.security.access.AccessDeniedException("You can only reopen your own complaint");
        }
        if (complaint.getStatus() != ComplaintStatus.RESOLVED && complaint.getStatus() != ComplaintStatus.CLOSED) {
            throw new IllegalArgumentException("Only resolved or closed complaints can be reopened");
        }
        return transition(complaintId, ComplaintStatus.REOPENED, remarks, actor);
    }

    @Override
    @Transactional(readOnly=true)
    public List<StatusHistoryResponse> history(Long complaintId) {
        if (!complaintRepository.existsById(complaintId)) {
            throw new ResourceNotFoundException("Complaint not found with id: " + complaintId);
        }
        return statusHistoryRepository.findByComplaintIdOrderByCreatedAtDesc(complaintId).stream()
                .map(history -> new StatusHistoryResponse(
                        history.getId(), history.getPreviousStatus(), history.getNewStatus(),
                        history.getRemarks(),
                        history.getUpdatedBy() == null ? null : history.getUpdatedBy().getUsername(),
                        history.getCreatedAt()))
                .toList();
    }

    private void recordHistory(Complaint complaint, ComplaintStatus previous, ComplaintStatus next,
                               String remarks, String actor) {
        ComplaintStatusHistory history = new ComplaintStatusHistory();
        history.setComplaint(complaint);
        history.setPreviousStatus(previous);
        history.setNewStatus(next);
        history.setRemarks(remarks);
        if (actor != null) userRepository.findByUsername(actor).ifPresent(history::setUpdatedBy);
        statusHistoryRepository.save(history);
        if (complaint.getSubmittedBy()!=null) {
            notificationService.create(complaint.getSubmittedBy(),"Complaint status updated",
                    "Complaint "+complaint.getTicketId()+" changed to "+next+".");
        }
    }

    private void validateTransition(ComplaintStatus from, ComplaintStatus to) {
        Map<ComplaintStatus, Set<ComplaintStatus>> allowed = Map.of(
                ComplaintStatus.SUBMITTED, Set.of(ComplaintStatus.UNDER_REVIEW, ComplaintStatus.REJECTED),
                ComplaintStatus.UNDER_REVIEW, Set.of(ComplaintStatus.ACCEPTED, ComplaintStatus.REJECTED),
                ComplaintStatus.ACCEPTED, Set.of(ComplaintStatus.ASSIGNED, ComplaintStatus.REJECTED),
                ComplaintStatus.ASSIGNED, Set.of(ComplaintStatus.IN_PROGRESS, ComplaintStatus.INVESTIGATION),
                ComplaintStatus.INVESTIGATION, Set.of(ComplaintStatus.IN_PROGRESS, ComplaintStatus.RESOLVED),
                ComplaintStatus.IN_PROGRESS, Set.of(
                        ComplaintStatus.INVESTIGATION, ComplaintStatus.RESOLVED, ComplaintStatus.REJECTED),
                ComplaintStatus.RESOLVED, Set.of(ComplaintStatus.CLOSED, ComplaintStatus.REOPENED),
                ComplaintStatus.CLOSED, Set.of(ComplaintStatus.REOPENED),
                ComplaintStatus.REOPENED, Set.of(ComplaintStatus.UNDER_REVIEW),
                ComplaintStatus.REJECTED, Set.of(ComplaintStatus.REOPENED));
        if (!allowed.getOrDefault(from, Set.of()).contains(to)) {
            throw new IllegalArgumentException("Invalid complaint status transition: " + from + " -> " + to);
        }
    }

    private void ensureAuthorizedOfficerAction(Complaint complaint, String actor) {
        if (actor == null) return;
        User user = userRepository.findByUsername(actor).orElse(null);
        if (user != null && user.getRole() == com.example.backend.enums.Role.WATER_OFFICER) {
            if (complaint.getAssignedOfficer() == null
                    || !complaint.getAssignedOfficer().getId().equals(user.getId())) {
                throw new org.springframework.security.access.AccessDeniedException("Complaint is not assigned to this officer");
            }
        }
    }

    @Override
    @Transactional(readOnly=true)
    public List<ComplaintResponse> getMyComplaints(String username) {
        return complaintRepository.findBySubmittedByUsernameOrderByCreatedAtDesc(username).stream()
                .map(ComplaintMapper::toResponse).toList();
    }

    @Override
    public void submitFeedback(Long complaintId, Integer rating, String comments, String username) {
        if (rating == null || rating < 1 || rating > 5) throw new IllegalArgumentException("Rating must be between 1 and 5");
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));
        if (complaint.getSubmittedBy() == null
                || !complaint.getSubmittedBy().getUsername().equals(username)) {
            throw new org.springframework.security.access.AccessDeniedException("You can only rate your own complaint");
        }
        if (complaint.getStatus() != ComplaintStatus.RESOLVED && complaint.getStatus() != ComplaintStatus.CLOSED) {
            throw new IllegalArgumentException("Feedback is only allowed after resolution");
        }
        ComplaintFeedback feedback = new ComplaintFeedback();
        feedback.setComplaint(complaint); feedback.setRating(rating); feedback.setComments(comments);
        feedbackRepository.save(feedback);
    }

    @Override
    @Transactional(readOnly=true)
    public List<ComplaintResponse> getAssignedComplaints(String username) {
        return complaintRepository.findByAssignedOfficerUsernameOrderByCreatedAtDesc(username).stream()
                .map(ComplaintMapper::toResponse).toList();
    }
}
