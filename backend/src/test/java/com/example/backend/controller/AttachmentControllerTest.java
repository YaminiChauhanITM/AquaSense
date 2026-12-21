package com.example.backend.controller;

import com.example.backend.entity.Complaint;
import com.example.backend.entity.ComplaintAttachment;
import com.example.backend.entity.User;
import com.example.backend.repository.ComplaintAttachmentRepository;
import com.example.backend.repository.ComplaintRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.TestingAuthenticationToken;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AttachmentControllerTest {
    @TempDir
    Path uploadDirectory;

    @Test
    void rejectsAnAttachmentLargerThanTheTenMibLimit() throws Exception {
        AttachmentController controller = new AttachmentController(mock(ComplaintRepository.class),
                mock(ComplaintAttachmentRepository.class), uploadDirectory.toString());
        MockMultipartFile file = new MockMultipartFile("file", "evidence.png", "image/png",
                new byte[10 * 1024 * 1024 + 1]);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.upload(3L, file, new TestingAuthenticationToken("citizen", null)));

        assertEquals("Attachment exceeds 10 MB", exception.getMessage());
    }

    @Test
    void rejectsContentThatDoesNotMatchItsDeclaredImageType() throws Exception {
        AttachmentController controller = new AttachmentController(mock(ComplaintRepository.class),
                mock(ComplaintAttachmentRepository.class), uploadDirectory.toString());
        MockMultipartFile file = new MockMultipartFile("file", "evidence.png", "image/png",
                "not a PNG".getBytes(java.nio.charset.StandardCharsets.UTF_8));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.upload(3L, file, new TestingAuthenticationToken("citizen", null)));

        assertEquals("Attachment content does not match its file type", exception.getMessage());
    }

    @Test
    void acceptsAnAttachmentAtTheTenMibBoundary() throws Exception {
        ComplaintRepository complaints = mock(ComplaintRepository.class);
        ComplaintAttachmentRepository attachments = mock(ComplaintAttachmentRepository.class);
        User citizen = new User();
        citizen.setId(7L);
        citizen.setUsername("citizen");
        Complaint complaint = new Complaint();
        complaint.setSubmittedBy(citizen);
        when(complaints.findById(3L)).thenReturn(java.util.Optional.of(complaint));
        when(attachments.save(any(ComplaintAttachment.class))).thenAnswer(invocation -> {
            ComplaintAttachment saved = invocation.getArgument(0);
            saved.setId(11L);
            return saved;
        });
        AttachmentController controller = new AttachmentController(complaints, attachments, uploadDirectory.toString());
        byte[] content = new byte[10 * 1024 * 1024];
        byte[] pngSignature = {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};
        System.arraycopy(pngSignature, 0, content, 0, pngSignature.length);
        MockMultipartFile file = new MockMultipartFile("file", "evidence.png", "image/png", content);

        var response = controller.upload(3L, file, new TestingAuthenticationToken("citizen", null));

        assertEquals(200, response.getStatusCode().value());
        org.mockito.ArgumentCaptor<ComplaintAttachment> saved =
                org.mockito.ArgumentCaptor.forClass(ComplaintAttachment.class);
        verify(attachments).save(saved.capture());
        assertEquals(10L * 1024 * 1024, saved.getValue().getFileSize());
        assertNotNull(saved.getValue().getStoredPath());
    }
}
