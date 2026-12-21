package com.example.backend.service;

import com.example.backend.entity.Complaint;
import com.example.backend.entity.SlaPolicy;
import com.example.backend.repository.ComplaintRepository;
import com.example.backend.repository.SlaPolicyRepository;
import com.example.backend.enums.ComplaintStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class SlaService {
    private final ComplaintRepository complaints;
    private final SlaPolicyRepository policies;
    public SlaService(ComplaintRepository complaints,SlaPolicyRepository policies){this.complaints=complaints;this.policies=policies;}

    public void applyPolicy(Complaint complaint){
        if(complaint.getCreatedAt()==null)return;
        SlaPolicy policy=policies.findByPriority(complaint.getPriority()).orElse(null);
        if(policy!=null)complaint.setSlaDeadline(complaint.getCreatedAt().plusHours(policy.getResolutionHours()));
    }

    public Map<String,Object> breached(){
        LocalDateTime now=LocalDateTime.now();
        List<Complaint> overdue=complaints.findAll().stream().filter(c->c.getSlaDeadline()!=null&&c.getSlaDeadline().isBefore(now)
                &&c.getStatus()!=ComplaintStatus.RESOLVED&&c.getStatus()!=ComplaintStatus.CLOSED&&c.getStatus()!=ComplaintStatus.REJECTED).toList();
        return Map.of("overdueCount",overdue.size(),"complaints",overdue.stream().map(c->Map.of(
                "id",c.getId(),"ticketId",c.getTicketId()==null?"":c.getTicketId(),"deadline",c.getSlaDeadline().toString())).toList());
    }
}
