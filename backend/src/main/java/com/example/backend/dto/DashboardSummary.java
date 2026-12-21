package com.example.backend.dto;

import java.util.List;
import java.util.Map;

public class DashboardSummary {
    private long total,pending,resolved,rejected,critical;
    private Double averageResolutionHours;
    private double resolutionRate,slaCompliance;
    private Map<String,Long> byCategory,byPriority,byZone,weeklyTrend,monthlyTrend;
    private List<OfficerPerformance> officerPerformance;

    public DashboardSummary(){} public DashboardSummary(long total,long pending,long resolved,long rejected,long critical,
        Double averageResolutionHours,double resolutionRate,double slaCompliance,Map<String,Long> byCategory,
        Map<String,Long> byPriority,Map<String,Long> byZone,Map<String,Long> weeklyTrend,
        Map<String,Long> monthlyTrend,List<OfficerPerformance> officerPerformance){
        this.total=total;this.pending=pending;this.resolved=resolved;this.rejected=rejected;this.critical=critical;
        this.averageResolutionHours=averageResolutionHours;this.resolutionRate=resolutionRate;this.slaCompliance=slaCompliance;
        this.byCategory=byCategory;this.byPriority=byPriority;this.byZone=byZone;this.weeklyTrend=weeklyTrend;
        this.monthlyTrend=monthlyTrend;this.officerPerformance=officerPerformance;
    }
    public long getTotal(){return total;} public void setTotal(long total){this.total=total;}
    public long getPending(){return pending;} public void setPending(long pending){this.pending=pending;}
    public long getResolved(){return resolved;} public void setResolved(long resolved){this.resolved=resolved;}
    public long getRejected(){return rejected;} public void setRejected(long rejected){this.rejected=rejected;}
    public long getCritical(){return critical;} public void setCritical(long critical){this.critical=critical;}
    public Double getAverageResolutionHours(){return averageResolutionHours;} public void setAverageResolutionHours(Double averageResolutionHours){this.averageResolutionHours=averageResolutionHours;}
    public double getResolutionRate(){return resolutionRate;} public void setResolutionRate(double resolutionRate){this.resolutionRate=resolutionRate;}
    public double getSlaCompliance(){return slaCompliance;} public void setSlaCompliance(double slaCompliance){this.slaCompliance=slaCompliance;}
    public Map<String,Long> getByCategory(){return byCategory;} public void setByCategory(Map<String,Long> byCategory){this.byCategory=byCategory;}
    public Map<String,Long> getByPriority(){return byPriority;} public void setByPriority(Map<String,Long> byPriority){this.byPriority=byPriority;}
    public Map<String,Long> getByZone(){return byZone;} public void setByZone(Map<String,Long> byZone){this.byZone=byZone;}
    public Map<String,Long> getWeeklyTrend(){return weeklyTrend;} public void setWeeklyTrend(Map<String,Long> weeklyTrend){this.weeklyTrend=weeklyTrend;}
    public Map<String,Long> getMonthlyTrend(){return monthlyTrend;} public void setMonthlyTrend(Map<String,Long> monthlyTrend){this.monthlyTrend=monthlyTrend;}
    public List<OfficerPerformance> getOfficerPerformance(){return officerPerformance;} public void setOfficerPerformance(List<OfficerPerformance> officerPerformance){this.officerPerformance=officerPerformance;}
}
