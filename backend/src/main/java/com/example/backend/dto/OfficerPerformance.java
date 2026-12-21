package com.example.backend.dto;

public class OfficerPerformance {
    private String officer; private long assigned,resolved; private double resolutionRate;
    public OfficerPerformance(){} public OfficerPerformance(String officer,long assigned,long resolved,double resolutionRate){this.officer=officer;this.assigned=assigned;this.resolved=resolved;this.resolutionRate=resolutionRate;}
    public String getOfficer(){return officer;} public void setOfficer(String officer){this.officer=officer;}
    public long getAssigned(){return assigned;} public void setAssigned(long assigned){this.assigned=assigned;}
    public long getResolved(){return resolved;} public void setResolved(long resolved){this.resolved=resolved;}
    public double getResolutionRate(){return resolutionRate;} public void setResolutionRate(double resolutionRate){this.resolutionRate=resolutionRate;}
}
