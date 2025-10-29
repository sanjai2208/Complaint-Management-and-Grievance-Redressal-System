package com.project.cms.attachment;

import com.project.cms.attachment.dto.AttachmentResponse;
import com.project.cms.audit.AuditService;
import com.project.cms.complaint.Complaint;
import com.project.cms.complaint.ComplaintRepository;
import com.project.cms.error.NotFoundException;
import com.project.cms.model.Role;
import com.project.cms.storage.StorageProperties;
import com.project.cms.user.User;
import com.project.cms.user.UserRepo; // use your actual repo name
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AttachmentService {

    private final AttachmentRepository repo;
    private final ComplaintRepository complaintRepo;
    private final UserRepo userRepo;
    private final StorageProperties storageProps;
    private final AuditService auditService;

    public AttachmentService(AttachmentRepository repo,
                             ComplaintRepository complaintRepo,
                             UserRepo userRepo,
                             StorageProperties storageProps,
                             AuditService auditService) {
        this.repo = repo;
        this.complaintRepo = complaintRepo;
        this.userRepo = userRepo;
        this.storageProps = storageProps;
        this.auditService = auditService;
    }

    private boolean isStaffOrAdmin(User u) {
        return u.getRoles().contains(Role.STAFF) || u.getRoles().contains(Role.ADMIN);
    }

    private boolean canView(User actor, Complaint c) {
        boolean reporter = c.getReporter() != null && c.getReporter().getEmail().equalsIgnoreCase(actor.getEmail());
        return isStaffOrAdmin(actor) || reporter;
    }

    @Transactional
    public Attachment upload(String actorEmail, UUID complaintId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }
        String contentType = file.getContentType();
        if (storageProps.getAllowedContentTypes() != null && !storageProps.getAllowedContentTypes().isEmpty()) {
            boolean allowed = storageProps.getAllowedContentTypes().stream().anyMatch(p -> {
                String pat = p.trim();
                if (pat.endsWith("/*")) return contentType != null && contentType.startsWith(pat.substring(0, pat.length() - 1));
                return pat.equalsIgnoreCase(contentType);
            });
            if (!allowed) throw new IllegalArgumentException("Unsupported content type: " + contentType);
        }

        User actor = userRepo.findByEmail(actorEmail.toLowerCase()).orElseThrow();
        Complaint c = complaintRepo.findById(complaintId).orElseThrow(() -> new NotFoundException("Complaint not found"));
        if (!canView(actor, c)) throw new AccessDeniedException("Not allowed to upload to this complaint");

        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "file" : file.getOriginalFilename());
        String ext = "";
        int dot = original.lastIndexOf('.');
        if (dot > 0 && dot < original.length() - 1) ext = original.substring(dot);

        String stored = java.util.UUID.randomUUID().toString() + ext;

        Path baseDir = Paths.get(storageProps.getUploadDir()).toAbsolutePath().normalize();
        Path dir = baseDir.resolve("complaints").resolve(complaintId.toString());

        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(stored);
            file.transferTo(target);

            Attachment att = new Attachment();
            att.setComplaint(c);
            att.setUploader(actor);
            att.setOriginalFilename(original);
            att.setStoredFilename(stored);
            att.setContentType(contentType == null ? "application/octet-stream" : contentType);
            att.setSize(file.getSize());
            att.setStoragePath(target.toString());

            var saved = repo.save(att);
            auditService.logAttachmentUploaded(c.getId(), original);
            return saved;
        } catch (Exception e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }

    @Transactional(readOnly = true)
    public List<AttachmentResponse> listAsDto(String actorEmail, UUID complaintId) {
        User actor = userRepo.findByEmail(actorEmail.toLowerCase()).orElseThrow();
        Complaint c = complaintRepo.findById(complaintId).orElseThrow(() -> new NotFoundException("Complaint not found"));
        if (!canView(actor, c)) throw new AccessDeniedException("Not allowed to view attachments for this complaint");

        // within transaction: safe to access att.getComplaint().getId()
        return repo.findByComplaintIdOrderByCreatedAtAsc(complaintId).stream()
                .map(att -> {
                    AttachmentResponse resp = new AttachmentResponse();
                    resp.setId(att.getId());
                    resp.setComplaintId(att.getComplaint().getId());
                    resp.setOriginalFilename(att.getOriginalFilename());
                    resp.setContentType(att.getContentType());
                    resp.setSize(att.getSize());
                    resp.setCreatedAt(att.getCreatedAt());
                    return resp;
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ResourceWithMeta download(String actorEmail, UUID attachmentId) {
        User actor = userRepo.findByEmail(actorEmail.toLowerCase()).orElseThrow();
        Attachment att = repo.findById(attachmentId).orElseThrow(() -> new NotFoundException("Attachment not found"));
        Complaint c = att.getComplaint();
        if (!canView(actor, c)) throw new AccessDeniedException("Not allowed to download this attachment");

        try {
            Path path = Paths.get(att.getStoragePath());
            Resource resource = new UrlResource(path.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new NotFoundException("File not found on disk");
            }
            return new ResourceWithMeta(resource, att);
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid file path", e);
        }
    }

    public static class ResourceWithMeta {
        private final Resource resource;
        private final Attachment attachment;
        public ResourceWithMeta(Resource resource, Attachment attachment) { this.resource = resource; this.attachment = attachment; }
        public Resource getResource() { return resource; }
        public Attachment getAttachment() { return attachment; }
    }
}

