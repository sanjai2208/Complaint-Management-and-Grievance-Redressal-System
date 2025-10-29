package com.project.cms.complaint;

import com.project.cms.audit.AuditService;
import com.project.cms.common.PageResponse;
import com.project.cms.complaint.dto.ComplaintCreateRequest;
import com.project.cms.complaint.dto.ComplaintResponse;
import com.project.cms.error.NotFoundException;
import com.project.cms.user.User;
import com.project.cms.user.UserRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepo;
    private final UserRepo userRepo;
    private final AuditService auditService;

    public ComplaintService(ComplaintRepository complaintRepo, UserRepo userRepo, AuditService auditService) {
        this.complaintRepo = complaintRepo;
        this.userRepo = userRepo;
        this.auditService = auditService;
    }

    @Transactional
    public ComplaintResponse create(String reporterEmail, ComplaintCreateRequest req) {
        User reporter = userRepo.findByEmail(reporterEmail.toLowerCase())
                .orElseThrow(() -> new NotFoundException("Actor user not found"));
        Complaint c = new Complaint();
        c.setSubject(req.getSubject());
        c.setCategory(req.getCategory());
        c.setPriority(req.getPriority());
        c.setStatus(ComplaintStatus.OPEN);
        c.setDescription(req.getDescription());
        c.setReporter(reporter);

        Complaint saved = complaintRepo.save(c);
        auditService.logComplaintCreated(saved.getId(), saved.getSubject());
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public ComplaintResponse getById(UUID id, boolean staffOrAdmin, String requesterEmail) {
        Complaint c;
        if (staffOrAdmin) {
            c = complaintRepo.findById(id).orElseThrow(() -> new NotFoundException("Complaint not found"));
        } else {
            c = complaintRepo.findByIdForReporter(id, requesterEmail.toLowerCase())
                    .orElseThrow(() -> new NotFoundException("Complaint not found"));
        }
        return toDto(c);
    }

    @Transactional(readOnly = true)
    public PageResponse<ComplaintResponse> list(ComplaintStatus status, String category,
                                                boolean staffOrAdmin, String requesterEmail,
                                                Pageable pageable) {
        if (category != null && category.isBlank()) category = null;

        Page<Complaint> page = staffOrAdmin
                ? complaintRepo.findAllByFilters(status, category, pageable)
                : complaintRepo.findByReporterEmailAndFilters(requesterEmail.toLowerCase(), status, category, pageable);

        var content = page.getContent().stream().map(this::toDto).collect(Collectors.toList());
        return new PageResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Transactional
    public ComplaintResponse assign(UUID complaintId, String actorEmail, UUID assigneeId, boolean actorIsAdmin) {
        Complaint c = complaintRepo.findById(complaintId)
                .orElseThrow(() -> new NotFoundException("Complaint not found"));

        User actor = userRepo.findByEmail(actorEmail.toLowerCase())
                .orElseThrow(() -> new NotFoundException("Actor user not found"));

        User assignee;
        if (assigneeId == null) {
            assignee = actor; // self-assign
        } else {
            assignee = userRepo.findById(assigneeId)
                    .orElseThrow(() -> new NotFoundException("Assignee not found"));
            if (!actorIsAdmin && !assignee.getEmail().equalsIgnoreCase(actor.getEmail())) {
                throw new AccessDeniedException("Only admin can assign other users");
            }
        }

        c.setAssignedTo(assignee);
        Complaint saved = complaintRepo.save(c);
        auditService.logComplaintAssigned(saved.getId(), assignee.getEmail());
        return toDto(saved);
    }

    @Transactional
    public ComplaintResponse unassign(UUID complaintId, String actorEmail, boolean actorIsAdmin) {
        Complaint c = complaintRepo.findById(complaintId)
                .orElseThrow(() -> new NotFoundException("Complaint not found"));

        if (c.getAssignedTo() == null) {
            return toDto(c); // idempotent
        }

        if (!actorIsAdmin && !c.getAssignedTo().getEmail().equalsIgnoreCase(actorEmail)) {
            throw new AccessDeniedException("Only admin can unassign others");
        }

        c.setAssignedTo(null);
        Complaint saved = complaintRepo.save(c);
        auditService.logComplaintUnassigned(saved.getId());
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<ComplaintResponse> queueUnassigned(ComplaintStatus status, String category, Pageable pageable) {
        if (category != null && category.isBlank()) category = null;

        Page<Complaint> page;
        if (status != null && category != null) {
            page = complaintRepo.findByAssignedToIsNullAndStatusAndCategory(status, category, pageable);
        } else if (status != null) {
            page = complaintRepo.findByAssignedToIsNullAndStatus(status, pageable);
        } else if (category != null) {
            page = complaintRepo.findByAssignedToIsNullAndCategory(category, pageable);
        } else {
            page = complaintRepo.findByAssignedToIsNull(pageable);
        }

        var content = page.getContent().stream().map(this::toDto).collect(Collectors.toList());
        return new PageResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Transactional(readOnly = true)
    public PageResponse<ComplaintResponse> queueMine(String assigneeEmail, ComplaintStatus status, String category, Pageable pageable) {
        if (category != null && category.isBlank()) category = null;
        Page<Complaint> page = complaintRepo.findByAssigneeEmailAndFilters(assigneeEmail.toLowerCase(), status, category, pageable);
        var content = page.getContent().stream().map(this::toDto).collect(Collectors.toList());
        return new PageResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    private boolean isTransitionAllowed(ComplaintStatus from, ComplaintStatus to) {
        return switch (from) {
            case OPEN -> (to == ComplaintStatus.IN_PROGRESS || to == ComplaintStatus.RESOLVED || to == ComplaintStatus.REJECTED);
            case IN_PROGRESS -> (to == ComplaintStatus.RESOLVED || to == ComplaintStatus.REJECTED);
            case RESOLVED, REJECTED -> (to == ComplaintStatus.OPEN);
        };
    }

    @Transactional
    public ComplaintResponse updateStatus(UUID complaintId, ComplaintStatus toStatus, String note) {
        Complaint c = complaintRepo.findById(complaintId)
                .orElseThrow(() -> new NotFoundException("Complaint not found"));
        ComplaintStatus from = c.getStatus();
        if (!isTransitionAllowed(from, toStatus)) {
            throw new IllegalArgumentException("Invalid status transition: " + from + " -> " + toStatus);
        }
        c.setStatus(toStatus);
        Complaint saved = complaintRepo.save(c);
        auditService.logStatusChanged(saved.getId(), from.name(), toStatus.name());
        if (note != null && !note.isBlank()) {
            auditService.logCommentAdded(saved.getId(), "Status note: " + note);
        }
        return toDto(saved);
    }

    private ComplaintResponse toDto(Complaint c) {
        ComplaintResponse dto = new ComplaintResponse();
        dto.setId(c.getId());
        dto.setSubject(c.getSubject());
        dto.setCategory(c.getCategory());
        dto.setPriority(c.getPriority());
        dto.setStatus(c.getStatus());
        dto.setDescription(c.getDescription());
        if (c.getReporter() != null) {
            dto.setReporterId(c.getReporter().getId());
            dto.setReporterEmail(c.getReporter().getEmail());
        }
        if (c.getAssignedTo() != null) {
            dto.setAssignedToId(c.getAssignedTo().getId());
        }
        dto.setCreatedAt(c.getCreatedAt());
        dto.setUpdatedAt(c.getUpdatedAt());
        return dto;
    }
}
