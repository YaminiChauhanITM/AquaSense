package com.example.backend.service;

import com.example.backend.entity.Complaint;
import com.example.backend.repository.ComplaintRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;

@Service
public class ReportService {
    private final ComplaintRepository complaints;
    public ReportService(ComplaintRepository complaints){this.complaints=complaints;}

    public byte[] csv(LocalDate from,LocalDate to){
        List<Complaint> all=complaints.findAll();
        StringBuilder csv=new StringBuilder("ticket_id,category,status,priority,zone,created_at,resolved_at\n");
        for(Complaint c:all){
            if(c.getCreatedAt()==null)continue;
            LocalDate date=c.getCreatedAt().toLocalDate();
            if(from!=null&&date.isBefore(from))continue;
            if(to!=null&&date.isAfter(to))continue;
            csv.append(csv(c.getTicketId())).append(',').append(csv(c.getCategory()==null?"":c.getCategory().name()))
                    .append(',').append(csv(c.getStatus()==null?"":c.getStatus().name()))
                    .append(',').append(csv(c.getPriority()==null?"":c.getPriority().name()))
                    .append(',').append(csv(c.getZone())).append(',').append(c.getCreatedAt()).append(',')
                    .append(c.getResolvedAt()==null?"":c.getResolvedAt()).append('\n');
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] pdf(LocalDate from,LocalDate to){
        try {
            ByteArrayOutputStream output=new ByteArrayOutputStream();
            Document document=new Document();
            PdfWriter.getInstance(document,output);
            document.open();
            document.add(new Paragraph("AquaSense Complaint Resolution Report"));
            document.add(new Paragraph("Date range: "+from+" to "+to));
            for(Complaint c:complaints.findAll()){
                if(c.getCreatedAt()==null)continue;
                LocalDate date=c.getCreatedAt().toLocalDate();
                if(from!=null&&date.isBefore(from))continue;
                if(to!=null&&date.isAfter(to))continue;
                document.add(new Paragraph((c.getTicketId()==null?"":c.getTicketId())+" | "+
                        (c.getCategory()==null?"":c.getCategory())+" | "+
                        (c.getStatus()==null?"":c.getStatus())+" | "+
                        (c.getPriority()==null?"":c.getPriority())+" | "+c.getZone()));
            }
            document.close();
            return output.toByteArray();
        } catch(Exception exception){
            throw new IllegalStateException("Could not generate PDF report",exception);
        }
    }

    private String csv(String value){
        if(value==null)return "";
        String leadingContent=value.stripLeading();
        if(!leadingContent.isEmpty() && "=+-@".indexOf(leadingContent.charAt(0))>=0)value="'"+value;
        String escaped=value.replace("\"","\"\"");
        return "\"" + escaped + "\"";
    }
}
