package com.project.cms.comment;

import com.project.cms.audit.AuditService;
import com.project.cms.complaint.Complaint;
import com.project.cms.complaint.ComplaintRepository;
import com.project.cms.common.PageResponse;
import com.project.cms.comment.dto.CommentCreateRequest;
import com.project.cms.comment.dto.CommentResponse;
import com.project.cms.error.NotFoundException;
import com.project.cms.model.Role;
import com.project.cms.user.User;
import com.project.cms.user.UserRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
public class CommentService {

    private final CommentRepository commentRepo;
    private final ComplaintRepository complaintRepo;
    private final UserRepo userRepo;
    private final AuditService auditService;

    public CommentService(CommentRepository commentRepo, ComplaintRepository complaintRepo, UserRepo userRepo, AuditService auditService) {
        this.commentRepo = commentRepo;
        this.complaintRepo = complaintRepo;
        this.userRepo = userRepo;
        this.auditService = auditService;
    }

    private boolean canView(User actor, Complaint c) {
        boolean staffOrAdmin = actor.getRoles().contains(Role.STAFF) || actor.getRoles().contains(Role.ADMIN);
        boolean reporter = c.getReporter() != null && c.getReporter().getEmail().equalsIgnoreCase(actor.getEmail());
        return staffOrAdmin || reporter;
    }

    @Transactional
    public CommentResponse add(String actorEmail, java.util.UUID complaintId, CommentCreateRequest req) {
        User actor = userRepo.findByEmail(actorEmail.toLowerCase()).orElseThrow();
        Complaint c = complaintRepo.findById(complaintId)
                .orElseThrow(() -> new NotFoundException("Complaint not found"));

        if (!canView(actor, c)) {
            throw new AccessDeniedException("Not allowed to comment on this complaint");
        }

        Comment cm = new Comment();
        cm.setComplaint(c);
        cm.setAuthor(actor);
        cm.setContent(req.getContent());

        var saved = commentRepo.save(cm);
        auditService.logCommentAdded(c.getId(), "Comment by " + actor.getEmail());

        CommentResponse resp = new CommentResponse();
        resp.setId(saved.getId());
        resp.setAuthorId(actor.getId());
        resp.setAuthorEmail(actor.getEmail());
        resp.setContent(saved.getContent());
        resp.setCreatedAt(saved.getCreatedAt());
        return resp;
    }

    @Transactional(readOnly = true)
    public PageResponse<CommentResponse> list(java.util.UUID complaintId, String actorEmail, Pageable pageable) {
        User actor = userRepo.findByEmail(actorEmail.toLowerCase()).orElseThrow();
        Complaint c = complaintRepo.findById(complaintId)
                .orElseThrow(() -> new NotFoundException("Complaint not found"));

        if (!canView(actor, c)) {
            throw new AccessDeniedException("Not allowed to view comments on this complaint");
        }

        Page<Comment> page = commentRepo.findByComplaintId(complaintId, pageable);
        var content = page.getContent().stream().map(cm -> {
            CommentResponse r = new CommentResponse();
            r.setId(cm.getId());
            r.setAuthorId(cm.getAuthor().getId());
            r.setAuthorEmail(cm.getAuthor().getEmail());
            r.setContent(cm.getContent());
            r.setCreatedAt(cm.getCreatedAt());
            return r;
        }).collect(Collectors.toList());

        return new PageResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
