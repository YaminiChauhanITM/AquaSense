package com.example.backend.controller;

import com.example.backend.dto.ComplaintWorkflowDtos;
import com.example.backend.dto.ComplaintResponse;
import com.example.backend.service.ComplaintService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.example.backend.dto.ComplaintResponse;

@RestController
@RequestMapping("/api/officer")
public class OfficerController {
    private final ComplaintService complaintService;
    public OfficerController(ComplaintService complaintService){this.complaintService=complaintService;}

    @GetMapping("/complaints")
    public List<ComplaintResponse> assigned(Authentication authentication){
        return complaintService.getAssignedComplaints(authentication.getName());
    }

    @PutMapping("/complaints/{id}/accept")
    public ComplaintResponse accept(@PathVariable Long id,
                                    @RequestBody(required=false) ComplaintWorkflowDtos.StatusUpdate request,
                                    Authentication authentication) {
        return complaintService.transition(id,com.example.backend.enums.ComplaintStatus.IN_PROGRESS,
                request==null? "Accepted by officer":request.getRemarks(),authentication.getName());
    }

    @PutMapping("/complaints/{id}/investigation")
    public ComplaintResponse investigation(@PathVariable Long id,
                                           @RequestBody ComplaintWorkflowDtos.InvestigationUpdate request,
                                           Authentication authentication) {
        return complaintService.updateInvestigation(id,request.getInvestigationNotes(),request.getStatus(),
                request.getRemarks(),authentication.getName());
    }

    @PutMapping("/complaints/{id}/resolve")
    public ComplaintResponse resolve(@PathVariable Long id,
                                     @RequestBody ComplaintWorkflowDtos.ResolutionUpdate request,
                                     Authentication authentication) {
        return complaintService.resolve(id,request.getResolutionDetails(),request.getResolutionEvidence(),
                request.getRemarks(),authentication.getName());
    }
}
