package com.example.backend.service;

import com.example.backend.entity.Complaint;
import com.example.backend.repository.ComplaintRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReportServiceTest {
    @Test
    void prefixesSpreadsheetFormulaLikeValuesInCsvExports() {
        Complaint complaint = new Complaint();
        complaint.setCreatedAt(LocalDateTime.now());
        complaint.setZone("=HYPERLINK(\"https://attacker.example\")");
        ComplaintRepository complaints = mock(ComplaintRepository.class);
        when(complaints.findAll()).thenReturn(List.of(complaint));

        String csv = new String(new ReportService(complaints).csv(null, null), java.nio.charset.StandardCharsets.UTF_8);

        assertTrue(csv.contains("\"'=HYPERLINK(\"\"https://attacker.example\"\")\""));
    }
}
