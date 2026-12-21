package com.example.backend.dto;

import com.example.backend.enums.ComplaintStatus;
import java.time.LocalDateTime;

public class StatusHistoryResponse {
    private Long id; private ComplaintStatus previousStatus,newStatus; private String remarks,updatedBy; private LocalDateTime createdAt;
    public StatusHistoryResponse(){} public StatusHistoryResponse(Long id,ComplaintStatus previousStatus,ComplaintStatus newStatus,String remarks,String updatedBy,LocalDateTime createdAt){this.id=id;this.previousStatus=previousStatus;this.newStatus=newStatus;this.remarks=remarks;this.updatedBy=updatedBy;this.createdAt=createdAt;}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public ComplaintStatus getPreviousStatus(){return previousStatus;} public void setPreviousStatus(ComplaintStatus previousStatus){this.previousStatus=previousStatus;}
    public ComplaintStatus getNewStatus(){return newStatus;} public void setNewStatus(ComplaintStatus newStatus){this.newStatus=newStatus;}
    public String getRemarks(){return remarks;} public void setRemarks(String remarks){this.remarks=remarks;}
    public String getUpdatedBy(){return updatedBy;} public void setUpdatedBy(String updatedBy){this.updatedBy=updatedBy;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime createdAt){this.createdAt=createdAt;}
}
