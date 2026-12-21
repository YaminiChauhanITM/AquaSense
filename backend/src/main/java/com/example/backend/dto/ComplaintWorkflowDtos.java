package com.example.backend.dto;

import com.example.backend.enums.ComplaintPriority;
import com.example.backend.enums.ComplaintStatus;

public class ComplaintWorkflowDtos {
    public static class StatusUpdate { private ComplaintStatus status; private String remarks;
        public ComplaintStatus getStatus(){return status;} public void setStatus(ComplaintStatus status){this.status=status;}
        public String getRemarks(){return remarks;} public void setRemarks(String remarks){this.remarks=remarks;} }
    public static class Assignment { private Long officerId; private ComplaintPriority priority; private String remarks;
        public Long getOfficerId(){return officerId;} public void setOfficerId(Long officerId){this.officerId=officerId;}
        public ComplaintPriority getPriority(){return priority;} public void setPriority(ComplaintPriority priority){this.priority=priority;}
        public String getRemarks(){return remarks;} public void setRemarks(String remarks){this.remarks=remarks;} }
    public static class InvestigationUpdate { private String investigationNotes,remarks; private ComplaintStatus status;
        public String getInvestigationNotes(){return investigationNotes;} public void setInvestigationNotes(String investigationNotes){this.investigationNotes=investigationNotes;}
        public ComplaintStatus getStatus(){return status;} public void setStatus(ComplaintStatus status){this.status=status;}
        public String getRemarks(){return remarks;} public void setRemarks(String remarks){this.remarks=remarks;} }
    public static class ResolutionUpdate { private String resolutionDetails,resolutionEvidence,remarks;
        public String getResolutionDetails(){return resolutionDetails;} public void setResolutionDetails(String resolutionDetails){this.resolutionDetails=resolutionDetails;}
        public String getResolutionEvidence(){return resolutionEvidence;} public void setResolutionEvidence(String resolutionEvidence){this.resolutionEvidence=resolutionEvidence;}
        public String getRemarks(){return remarks;} public void setRemarks(String remarks){this.remarks=remarks;} }
    public static class FeedbackRequest { private Integer rating; private String comments;
        public Integer getRating(){return rating;} public void setRating(Integer rating){this.rating=rating;}
        public String getComments(){return comments;} public void setComments(String comments){this.comments=comments;} }
}
