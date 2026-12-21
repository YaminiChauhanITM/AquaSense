package com.example.backend.entity;

import com.example.backend.enums.ComplaintPriority;
import jakarta.persistence.*;

@Entity
@Table(name="sla_policies")
public class SlaPolicy {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    @Column(nullable=false,unique=true,length=20)
    private ComplaintPriority priority;
    @Column(name="resolution_hours",nullable=false)
    private Integer resolutionHours;
    @Column(nullable=false)
    private boolean active=true;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public ComplaintPriority getPriority(){return priority;} public void setPriority(ComplaintPriority priority){this.priority=priority;}
    public Integer getResolutionHours(){return resolutionHours;} public void setResolutionHours(Integer resolutionHours){this.resolutionHours=resolutionHours;}
    public boolean isActive(){return active;} public void setActive(boolean active){this.active=active;}
}
