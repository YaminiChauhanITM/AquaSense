package com.example.backend.controller;

import com.example.backend.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin/reports")
public class ReportController {
    private final ReportService reports;
    public ReportController(ReportService reports){this.reports=reports;}

    @GetMapping("/csv")
    public ResponseEntity<byte[]> csv(@RequestParam(required=false)@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)LocalDate from,
                                      @RequestParam(required=false)@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)LocalDate to){
        byte[] data=reports.csv(from,to);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=aquasense-complaints.csv")
                .contentType(MediaType.parseMediaType("text/csv")).body(data);
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> pdf(@RequestParam(required=false)@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)LocalDate from,
                                      @RequestParam(required=false)@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)LocalDate to){
        byte[] data=reports.pdf(from,to);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=aquasense-complaints.pdf")
                .contentType(MediaType.APPLICATION_PDF).body(data);
    }
}
