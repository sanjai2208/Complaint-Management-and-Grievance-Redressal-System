package com.project.cms.attachment;

import com.project.cms.attachment.dto.AttachmentResponse;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class AttachmentController {

    private final AttachmentService service;

    public AttachmentController(AttachmentService service) {
        this.service = service;
    }

    @Operation(summary = "Upload attachment to complaint (multipart/form-data with key 'file')")
    @PostMapping(value = "/complaints/{id}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AttachmentResponse> upload(@PathVariable UUID id,
                                                     @RequestPart("file") MultipartFile file,
                                                     Authentication auth) {
        var att = service.upload(auth.getName(), id, file);
        AttachmentResponse resp = new AttachmentResponse();
        resp.setId(att.getId());
        resp.setComplaintId(att.getComplaint().getId());
        resp.setOriginalFilename(att.getOriginalFilename());
        resp.setContentType(att.getContentType());
        resp.setSize(att.getSize());
        resp.setCreatedAt(att.getCreatedAt());
        return ResponseEntity.status(201).body(resp);
    }

    @Operation(summary = "List attachments for a complaint")
    @GetMapping("/complaints/{id}/attachments")
    public ResponseEntity<List<AttachmentResponse>> list(@PathVariable UUID id, Authentication auth) {
        var list = service.listAsDto(auth.getName(), id);
        return ResponseEntity.ok(list);
    }

    @Operation(summary = "Download attachment by ID")
    @GetMapping("/attachments/{attachmentId}/download")
    public ResponseEntity<Resource> download(@PathVariable UUID attachmentId, Authentication auth) {
        var res = service.download(auth.getName(), attachmentId);
        Resource file = res.getResource();
        var att = res.getAttachment();
        String encoded = URLEncoder.encode(att.getOriginalFilename(), StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(att.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .contentLength(att.getSize())
                .body(file);
    }
}
