package com.example.backend.controller;

import com.example.backend.repository.ComplaintRepository;
import com.example.backend.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReportControllerTest {
    @Test
    void pdfEndpointReturnsPdfBytesWithPdfContentTypeAndFilename() {
        ComplaintRepository complaints = mock(ComplaintRepository.class);
        when(complaints.findAll()).thenReturn(java.util.List.of());
        ReportService reportService = new ReportService(complaints);
        ReportController controller = new ReportController(reportService);

        var response = controller.pdf(null, null);

        assertEquals(MediaType.APPLICATION_PDF, response.getHeaders().getContentType());
        assertEquals("attachment; filename=aquasense-complaints.pdf",
                response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION));
        assertTrue(new String(response.getBody(), 0, 5, java.nio.charset.StandardCharsets.US_ASCII).startsWith("%PDF-"));
    }
}
