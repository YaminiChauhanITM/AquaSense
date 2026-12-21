package com.example.backend.service;

import com.example.backend.repository.*;
import com.example.backend.entity.Complaint;
import com.example.backend.entity.User;
import com.example.backend.enums.ComplaintStatus;
import com.example.backend.enums.ComplaintPriority;
import com.example.backend.enums.Role;
import com.example.backend.service.impl.ComplaintServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ComplaintServiceImplTest {
    @Mock ComplaintRepository complaintRepository;
    @Mock ComplaintStatusHistoryRepository historyRepository;
    @Mock UserRepository userRepository;
    @Mock ComplaintFeedbackRepository feedbackRepository;
    @Mock SlaPolicyRepository slaPolicyRepository;
    @Mock NotificationRepository notificationRepository;

    @Test
    void serviceCanBeConstructedWithDependencies() {
        PriorityEngine priority=new PriorityEngine();
        SlaService sla=new SlaService(complaintRepository, slaPolicyRepository);
        NotificationService notifications=new NotificationService(notificationRepository);
        new ComplaintServiceImpl(complaintRepository,historyRepository,userRepository,feedbackRepository,
                priority,sla,notifications);
    }

    @Test
    void assignedOfficerCanMoveInProgressComplaintIntoInvestigation() {
        User officer = new User();
        officer.setId(9L);
        officer.setUsername("officer");
        officer.setRole(Role.WATER_OFFICER);

        Complaint complaint = new Complaint();
        complaint.setId(3L);
        complaint.setStatus(ComplaintStatus.IN_PROGRESS);
        complaint.setAssignedOfficer(officer);

        when(complaintRepository.findById(3L)).thenReturn(Optional.of(complaint));
        when(userRepository.findByUsername("officer")).thenReturn(Optional.of(officer));
        when(complaintRepository.save(complaint)).thenReturn(complaint);

        ComplaintServiceImpl service = new ComplaintServiceImpl(
                complaintRepository,
                historyRepository,
                userRepository,
                feedbackRepository,
                new PriorityEngine(),
                new SlaService(complaintRepository, slaPolicyRepository),
                new NotificationService(notificationRepository));

        service.transition(3L, ComplaintStatus.INVESTIGATION, "Investigation started", "officer");

        assertEquals(ComplaintStatus.INVESTIGATION, complaint.getStatus());
    }

    @Test
    void assignmentPreservesCalculatedPriorityWhenAdminDoesNotChangeIt() {
        User officer = new User();
        officer.setId(9L);
        officer.setRole(Role.WATER_OFFICER);
        Complaint complaint = new Complaint();
        complaint.setId(3L);
        complaint.setStatus(ComplaintStatus.ACCEPTED);
        complaint.setPriority(ComplaintPriority.CRITICAL);
        when(complaintRepository.findById(3L)).thenReturn(Optional.of(complaint));
        when(userRepository.findById(9L)).thenReturn(Optional.of(officer));
        when(complaintRepository.save(complaint)).thenReturn(complaint);

        ComplaintServiceImpl service = new ComplaintServiceImpl(complaintRepository, historyRepository, userRepository,
                feedbackRepository, new PriorityEngine(), new SlaService(complaintRepository, slaPolicyRepository),
                new NotificationService(notificationRepository));

        service.assign(3L, 9L, null, "Assign without priority change", null);

        assertEquals(ComplaintPriority.CRITICAL, complaint.getPriority());
        verify(complaintRepository).save(complaint);
    }

    @Test
    void assignmentAcceptsAnExplicitAdminPriorityChange() {
        User officer = new User();
        officer.setId(9L);
        officer.setRole(Role.WATER_OFFICER);
        Complaint complaint = new Complaint();
        complaint.setId(3L);
        complaint.setStatus(ComplaintStatus.ACCEPTED);
        complaint.setPriority(ComplaintPriority.CRITICAL);
        when(complaintRepository.findById(3L)).thenReturn(Optional.of(complaint));
        when(userRepository.findById(9L)).thenReturn(Optional.of(officer));
        when(complaintRepository.save(complaint)).thenReturn(complaint);

        ComplaintServiceImpl service = new ComplaintServiceImpl(complaintRepository, historyRepository, userRepository,
                feedbackRepository, new PriorityEngine(), new SlaService(complaintRepository, slaPolicyRepository),
                new NotificationService(notificationRepository));

        service.assign(3L, 9L, ComplaintPriority.LOW, "Admin explicitly changed priority", null);

        assertEquals(ComplaintPriority.LOW, complaint.getPriority());
    }
}
