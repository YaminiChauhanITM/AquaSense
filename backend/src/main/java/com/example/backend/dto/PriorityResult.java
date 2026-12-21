package com.example.backend.dto;

import com.example.backend.enums.ComplaintPriority;
import java.util.List;

public class PriorityResult {
    private ComplaintPriority priority;
    private List<String> reasons;
    public PriorityResult(){} public PriorityResult(ComplaintPriority priority,List<String> reasons){this.priority=priority;this.reasons=reasons;}
    public ComplaintPriority getPriority(){return priority;} public void setPriority(ComplaintPriority priority){this.priority=priority;}
    public List<String> getReasons(){return reasons;} public void setReasons(List<String> reasons){this.reasons=reasons;}
}
