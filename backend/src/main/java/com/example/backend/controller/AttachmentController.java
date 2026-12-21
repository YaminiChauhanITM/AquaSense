package com.example.backend.controller;

import com.example.backend.entity.Complaint;
import com.example.backend.entity.ComplaintAttachment;
import com.example.backend.repository.ComplaintAttachmentRepository;
import com.example.backend.repository.ComplaintRepository;
import com.example.backend.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.Authentication;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/complaints")
public class AttachmentController {
    private final ComplaintRepository complaints;
    private final ComplaintAttachmentRepository attachments;
    private final String uploadRoot;
    private static final long MAX_SIZE=10*1024*1024;
    private static final Set<String> ALLOWED_TYPES=Set.of("image/jpeg","image/png","application/pdf");

    public AttachmentController(ComplaintRepository complaints,ComplaintAttachmentRepository attachments,
                                @Value("${app.upload.dir:uploads/aquasense}") String uploadDir) throws Exception {
        this.complaints=complaints; this.attachments=attachments;
        this.uploadRoot=Paths.get(uploadDir).toAbsolutePath().normalize().toString();
        Files.createDirectories(Paths.get(this.uploadRoot));
    }

    @PostMapping(value="/{id}/attachments", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(@PathVariable Long id,@RequestParam("file") MultipartFile file,
                                    Authentication authentication) throws Exception {
        if(file.isEmpty()) throw new IllegalArgumentException("Attachment cannot be empty");
        if(file.getSize()>MAX_SIZE) throw new IllegalArgumentException("Attachment exceeds 10 MB");
        if(!ALLOWED_TYPES.contains(file.getContentType())) throw new IllegalArgumentException("Only JPG, PNG and PDF attachments are allowed");
        if(!hasExpectedSignature(file)) throw new IllegalArgumentException("Attachment content does not match its file type");
        Complaint complaint=complaints.findById(id).orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
        if (complaint.getSubmittedBy() == null
                || !complaint.getSubmittedBy().getUsername().equals(authentication.getName())) {
            throw new org.springframework.security.access.AccessDeniedException("You can only upload to your own complaint");
        }
        String safeName=UUID.randomUUID()+"-"+Path.of(file.getOriginalFilename()==null?"attachment":file.getOriginalFilename()).getFileName();
        Path destination=Paths.get(uploadRoot).resolve(safeName);
        Files.copy(file.getInputStream(),destination,StandardCopyOption.REPLACE_EXISTING);
        ComplaintAttachment attachment=new ComplaintAttachment();
        attachment.setComplaint(complaint); attachment.setFileName(file.getOriginalFilename()); attachment.setStoredPath(destination.toString());
        attachment.setContentType(file.getContentType()); attachment.setFileSize(file.getSize());
        attachments.save(attachment);
        return ResponseEntity.ok(java.util.Map.of("id",attachment.getId(),"fileName",attachment.getFileName()));
    }

    private boolean hasExpectedSignature(MultipartFile file) throws java.io.IOException {
        byte[] signature;
        try (InputStream input = file.getInputStream()) {
            signature = input.readNBytes(8);
        }
        return switch (file.getContentType()) {
            case "image/jpeg" -> signature.length >= 3 && (signature[0] & 0xff) == 0xff
                    && (signature[1] & 0xff) == 0xd8 && (signature[2] & 0xff) == 0xff;
            case "image/png" -> java.util.Arrays.equals(signature,
                    new byte[]{(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a});
            case "application/pdf" -> signature.length >= 5
                    && new String(signature, 0, 5, java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-");
            default -> false;
        };
    }
}
