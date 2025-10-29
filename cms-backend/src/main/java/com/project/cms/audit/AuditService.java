package com.project.cms.audit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuditService {

    private final AuditLogRepository repo;

    public AuditService(AuditLogRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public AuditLog logComplaintCreated(UUID complaintId, String subject) {
        AuditLog log = new AuditLog();
        log.setAction(AuditAction.COMPLAINT_CREATED);
        log.setEntityType("Complaint");
        log.setEntityId(complaintId);
        log.setDetails("Complaint created: " + subject);
        return repo.save(log);
    }

    @Transactional
    public AuditLog logComplaintAssigned(UUID complaintId, String toEmail) {
        AuditLog log = new AuditLog();
        log.setAction(AuditAction.COMPLAINT_ASSIGNED);
        log.setEntityType("Complaint");
        log.setEntityId(complaintId);
        log.setDetails("Assigned to: " + toEmail);
        return repo.save(log);
    }

    @Transactional
    public AuditLog logComplaintUnassigned(UUID complaintId) {
        AuditLog log = new AuditLog();
        log.setAction(AuditAction.COMPLAINT_UNASSIGNED);
        log.setEntityType("Complaint");
        log.setEntityId(complaintId);
        log.setDetails("Unassigned");
        return repo.save(log);
    }

    @Transactional
    public AuditLog logStatusChanged(UUID complaintId, String from, String to) {
        AuditLog log = new AuditLog();
        log.setAction(AuditAction.STATUS_CHANGED);
        log.setEntityType("Complaint");
        log.setEntityId(complaintId);
        log.setDetails("Status: " + from + " -> " + to);
        return repo.save(log);
    }

    @Transactional
    public AuditLog logCommentAdded(UUID complaintId, String summary) {
        AuditLog log = new AuditLog();
        log.setAction(AuditAction.COMMENT_ADDED);
        log.setEntityType("Complaint");
        log.setEntityId(complaintId);
        log.setDetails(summary);
        return repo.save(log);
    }

    @Transactional
    public AuditLog logAttachmentUploaded(UUID complaintId, String filename) {
        AuditLog log = new AuditLog();
        log.setAction(AuditAction.ATTACHMENT_UPLOADED);
        log.setEntityType("Complaint");
        log.setEntityId(complaintId);
        log.setDetails("File: " + filename);
        return repo.save(log);
    }
}
