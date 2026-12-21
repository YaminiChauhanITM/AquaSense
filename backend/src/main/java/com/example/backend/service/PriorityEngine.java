package com.example.backend.service;

import com.example.backend.dto.ComplaintCreateRequest;
import com.example.backend.dto.PriorityResult;
import com.example.backend.entity.Complaint;
import com.example.backend.enums.ComplaintPriority;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PriorityEngine {
    public PriorityResult calculate(ComplaintCreateRequest request, long repeatCount) {
        List<String> reasons=new ArrayList<>();
        int score=0;
        if(request.getCategory()!=null) {
            if(request.getCategory().name().contains("CONTAMINATION")||request.getCategory().name().contains("NO_WATER")){score+=4;reasons.add("High-impact category");}
        }
        if("CRITICAL".equalsIgnoreCase(request.getSeverity())||"HIGH".equalsIgnoreCase(request.getSeverity())){score+=4;reasons.add("Reported severity is "+request.getSeverity());}
        if(request.getAffectedHouseholds()!=null && request.getAffectedHouseholds()>=50){score+=3;reasons.add("Affects 50 or more households");}
        if(request.getIssueDurationHours()!=null && request.getIssueDurationHours()>=24){score+=2;reasons.add("Issue has lasted 24 hours or more");}
        if(repeatCount>=3){score+=3;reasons.add("3 or more repeat complaints in the area");}
        ComplaintPriority priority=score>=8?ComplaintPriority.CRITICAL:score>=5?ComplaintPriority.HIGH:score>=2?ComplaintPriority.MEDIUM:ComplaintPriority.LOW;
        if(reasons.isEmpty())reasons.add("No high-risk indicators detected");
        return new PriorityResult(priority,reasons);
    }

    public PriorityResult calculateExisting(Complaint complaint, long repeatCount) {
        ComplaintCreateRequest request=new ComplaintCreateRequest();
        request.setCategory(complaint.getCategory());
        request.setSeverity(complaint.getSeverity());
        request.setAffectedHouseholds(complaint.getAffectedHouseholds());
        request.setIssueDurationHours(complaint.getIssueDurationHours());
        return calculate(request,repeatCount);
    }
}
