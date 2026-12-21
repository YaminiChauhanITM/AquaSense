package com.example.backend.controller;

import com.example.backend.dto.ComplaintWorkflowDtos;
import com.example.backend.dto.ComplaintResponse;
import com.example.backend.dto.StatusHistoryResponse;
import com.example.backend.service.ComplaintService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.example.backend.entity.Complaint;
import com.example.backend.repository.ComplaintRepository;
import com.example.backend.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.time.LocalTime;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final ComplaintService complaintService;
    private final ComplaintRepository complaints;
    public AdminController(ComplaintService complaintService,ComplaintRepository complaints){this.complaintService=complaintService;this.complaints=complaints;}

    @GetMapping("/complaints/search")
    public Page<ComplaintResponse> search(
            @RequestParam(required=false) String ticketId,
            @RequestParam(required=false) String category,
            @RequestParam(required=false) String status,
            @RequestParam(required=false) String priority,
            @RequestParam(required=false) String zone,
            @RequestParam(required=false) Long officerId,
            @RequestParam(required=false)@DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required=false)@DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int size,
            @RequestParam(defaultValue="createdAt") String sort,
            @RequestParam(defaultValue="DESC") String direction) {
        Specification<Complaint> spec=Specification.where(null);
        if(ticketId!=null&&!ticketId.isBlank())spec=spec.and((root,q,b)->b.like(root.get("ticketId"),"%"+ticketId+"%"));
        if(category!=null&&!category.isBlank())spec=spec.and((root,q,b)->b.equal(root.get("category"),ComplaintCategory.valueOf(category)));
        if(status!=null&&!status.isBlank())spec=spec.and((root,q,b)->b.equal(root.get("status"),ComplaintStatus.valueOf(status)));
        if(priority!=null&&!priority.isBlank())spec=spec.and((root,q,b)->b.equal(root.get("priority"),ComplaintPriority.valueOf(priority)));
        if(zone!=null&&!zone.isBlank())spec=spec.and((root,q,b)->b.equal(root.get("zone"),zone));
        if(officerId!=null)spec=spec.and((root,q,b)->b.equal(root.get("assignedOfficer").get("id"),officerId));
        if(from!=null)spec=spec.and((root,q,b)->b.greaterThanOrEqualTo(root.get("createdAt"),from.atStartOfDay()));
        if(to!=null)spec=spec.and((root,q,b)->b.lessThan(root.get("createdAt"),to.plusDays(1).atStartOfDay()));
        Pageable pageable=PageRequest.of(page,size,Sort.Direction.valueOf(direction),sort);
        return complaints.findAll(spec,pageable).map(c->{
            ComplaintResponse r=new ComplaintResponse();r.setId(c.getId());r.setTicketId(c.getTicketId());r.setName(c.getName());
            r.setZone(c.getZone());r.setStatus(c.getStatus());r.setPriority(c.getPriority());r.setCategory(c.getCategory());
            r.setCreatedAt(c.getCreatedAt());r.setAssignedOfficerId(c.getAssignedOfficer()==null?null:c.getAssignedOfficer().getId());return r;
        });
    }

    @PutMapping("/complaints/{id}/assign")
    public ComplaintResponse assign(@PathVariable Long id,
                                    @RequestBody ComplaintWorkflowDtos.Assignment request,
                                    Authentication authentication) {
        return complaintService.assign(id,request.getOfficerId(),request.getPriority(),request.getRemarks(),authentication.getName());
    }

    @PutMapping("/complaints/{id}/status")
    public ComplaintResponse status(@PathVariable Long id,
                                    @RequestBody ComplaintWorkflowDtos.StatusUpdate request,
                                    Authentication authentication) {
        return complaintService.transition(id,request.getStatus(),request.getRemarks(),authentication.getName());
    }

    @GetMapping("/complaints/{id}/history")
    public List<StatusHistoryResponse> history(@PathVariable Long id){return complaintService.history(id);}
}
