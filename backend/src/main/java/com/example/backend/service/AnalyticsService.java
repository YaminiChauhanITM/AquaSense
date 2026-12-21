package com.example.backend.service;

import com.example.backend.dto.DashboardSummary;
import com.example.backend.entity.Complaint;
import com.example.backend.entity.User;
import com.example.backend.dto.OfficerPerformance;
import com.example.backend.enums.ComplaintStatus;
import com.example.backend.repository.ComplaintRepository;
import com.example.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly=true)
public class AnalyticsService {
    private final ComplaintRepository complaints;
    private final UserRepository users;
    public AnalyticsService(ComplaintRepository complaints,UserRepository users){this.complaints=complaints;this.users=users;}

    public DashboardSummary summary(){
        List<Complaint> all=complaints.findAll();
        long resolved=all.stream().filter(c->c.getStatus()==ComplaintStatus.RESOLVED||c.getStatus()==ComplaintStatus.CLOSED).count();
        long rejected=all.stream().filter(c->c.getStatus()==ComplaintStatus.REJECTED).count();
        long pending=all.size()-resolved-rejected;
        long critical=all.stream().filter(c->c.getPriority()!=null&&c.getPriority().name().equals("CRITICAL")).count();
        List<Double> resolutionHours=all.stream().filter(c->c.getResolvedAt()!=null)
                .map(c->(double)Duration.between(c.getCreatedAt(),c.getResolvedAt()).toHours()).toList();
        Double average=resolutionHours.isEmpty()?null:resolutionHours.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double resolutionRate=all.isEmpty()?0:(resolved*100.0/all.size());
        long withinSla=all.stream().filter(c->c.getResolvedAt()!=null&&c.getSlaDeadline()!=null&&
                !c.getResolvedAt().isAfter(c.getSlaDeadline())).count();
        long withDeadline=all.stream().filter(c->c.getSlaDeadline()!=null).count();
        double slaCompliance=withDeadline==0?100:(withinSla*100.0/withDeadline);

        Map<String,Long> byCategory=count(all,c->c.getCategory()==null?"UNSPECIFIED":c.getCategory().name());
        Map<String,Long> byPriority=count(all,c->c.getPriority()==null?"MEDIUM":c.getPriority().name());
        Map<String,Long> byZone=count(all,c->c.getZone()==null||c.getZone().isBlank()?"UNKNOWN":c.getZone());
        LocalDateTime now=LocalDateTime.now();
        Map<String,Long> monthlyTrend=new LinkedHashMap<>();
        DateTimeFormatter month=DateTimeFormatter.ofPattern("yyyy-MM");
        for(int i=5;i>=0;i--) {String key=now.minusMonths(i).format(month);monthlyTrend.put(key,0L);}
        all.forEach(c->{if(c.getCreatedAt()!=null){String key=c.getCreatedAt().format(month);monthlyTrend.computeIfPresent(key,(k,v)->v+1);}});
        Map<String,Long> weeklyTrend=new LinkedHashMap<>();
        DateTimeFormatter week=DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for(int i=6;i>=0;i--)weeklyTrend.put(now.minusDays(i).format(week),0L);
        all.forEach(c->{if(c.getCreatedAt()!=null){String key=c.getCreatedAt().format(week);weeklyTrend.computeIfPresent(key,(k,v)->v+1);}});

        List<OfficerPerformance> officers=users.findAll().stream()
                .filter(u->u.getRole()!=null&&u.getRole().name().equals("WATER_OFFICER"))
                .map(u->{
                    List<Complaint> assigned=all.stream().filter(c->c.getAssignedOfficer()!=null&&c.getAssignedOfficer().getId().equals(u.getId())).toList();
                    long resolvedCount=assigned.stream().filter(c->c.getStatus()==ComplaintStatus.RESOLVED||c.getStatus()==ComplaintStatus.CLOSED).count();
                    double rate=assigned.isEmpty()?0:(resolvedCount*100.0/assigned.size());
                    return new OfficerPerformance(u.getUsername(),assigned.size(),resolvedCount,rate);
                }).toList();
        return new DashboardSummary(all.size(),pending,resolved,rejected,critical,average,resolutionRate,slaCompliance,
                byCategory,byPriority,byZone,weeklyTrend,monthlyTrend,officers);
    }

    private Map<String,Long> count(List<Complaint> complaints,java.util.function.Function<Complaint,String> key){
        return complaints.stream().collect(Collectors.groupingBy(key,LinkedHashMap::new,Collectors.counting()));
    }
}
