package com.project.cms.complaint;

import com.project.cms.common.PageResponse;
import com.project.cms.comment.dto.CommentCreateRequest;
import com.project.cms.comment.dto.CommentResponse;
import com.project.cms.complaint.dto.AssignmentRequest;
import com.project.cms.complaint.dto.ComplaintCreateRequest;
import com.project.cms.complaint.dto.ComplaintResponse;
import com.project.cms.complaint.dto.StatusUpdateRequest;
import com.project.cms.comment.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import java.security.Principal;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Complaints")
@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService service;
    private final CommentService commentService;

    public ComplaintController(ComplaintService service, CommentService commentService) {
        this.service = service;
        this.commentService = commentService;
    }

    private boolean isStaffOrAdmin(Authentication auth) {
        return auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))
                || auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_STAFF"));
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    @Operation(summary = "Create a new complaint (authenticated users)")
    @PostMapping
    public ResponseEntity<ComplaintResponse> create(@Valid @RequestBody ComplaintCreateRequest req, Principal principal) {
        var dto = service.create(principal.getName(), req);
        return ResponseEntity.status(201).body(dto);
    }

    @Operation(summary = "Get a complaint by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ComplaintResponse> getById(@PathVariable UUID id, Authentication auth) {
        boolean staffOrAdmin = isStaffOrAdmin(auth);
        var dto = service.getById(id, staffOrAdmin, auth.getName());
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "List complaints (USER sees own; STAFF/ADMIN see all)")
    @GetMapping
    public ResponseEntity<PageResponse<ComplaintResponse>> list(
            @RequestParam(name = "status", required = false) ComplaintStatus status,
            @RequestParam(name = "category", required = false) String category,
            Authentication auth,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        boolean staffOrAdmin = isStaffOrAdmin(auth);
        var page = service.list(status, category, staffOrAdmin, auth.getName(), pageable);
        return ResponseEntity.ok(page);
    }

    @Operation(summary = "Assign complaint (STAFF can self-assign; ADMIN can assign anyone)")
    @PutMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ComplaintResponse> assign(@PathVariable UUID id,
                                                    @RequestBody(required = false) AssignmentRequest req,
                                                    Authentication auth) {
        var assigneeId = (req == null) ? null : req.getAssigneeId();
        boolean admin = isAdmin(auth);
        var dto = service.assign(id, auth.getName(), assigneeId, admin);
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Unassign complaint (STAFF can unassign self; ADMIN can unassign anyone)")
    @DeleteMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ComplaintResponse> unassign(@PathVariable UUID id, Authentication auth) {
        boolean admin = isAdmin(auth);
        var dto = service.unassign(id, auth.getName(), admin);
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Update complaint status (STAFF/ADMIN)")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ComplaintResponse> updateStatus(@PathVariable UUID id,
                                                          @Valid @RequestBody StatusUpdateRequest req) {
        var dto = service.updateStatus(id, req.getStatus(), req.getNote());
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Add comment to complaint (reporter and STAFF/ADMIN)")
    @PostMapping("/{id}/comments")
    public ResponseEntity<CommentResponse> addComment(@PathVariable UUID id,
                                                      @Valid @RequestBody CommentCreateRequest req,
                                                      Authentication auth) {
        var resp = commentService.add(auth.getName(), id, req);
        return ResponseEntity.status(201).body(resp);
    }

    @Operation(summary = "List comments for a complaint")
    @GetMapping("/{id}/comments")
    public ResponseEntity<PageResponse<CommentResponse>> listComments(@PathVariable UUID id,
                                                                      Authentication auth,
                                                                      @PageableDefault(sort = "createdAt", direction = Sort.Direction.ASC) Pageable pageable) {
        var page = commentService.list(id, auth.getName(), pageable);
        return ResponseEntity.ok(page);
    }

    @Operation(summary = "Queue: unassigned complaints (STAFF/ADMIN)")
    @GetMapping("/queue/unassigned")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<PageResponse<ComplaintResponse>> queueUnassigned(
            @RequestParam(name = "status", required = false, defaultValue = "OPEN") ComplaintStatus status,
            @RequestParam(name = "category", required = false) String category,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = service.queueUnassigned(status, category, pageable);
        return ResponseEntity.ok(page);
    }

    @Operation(summary = "Queue: my assigned complaints (STAFF/ADMIN)")
    @GetMapping("/queue/mine")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<PageResponse<ComplaintResponse>> queueMine(
            @RequestParam(name = "status", required = false) ComplaintStatus status,
            @RequestParam(name = "category", required = false) String category,
            Authentication auth,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = service.queueMine(auth.getName(), status, category, pageable);
        return ResponseEntity.ok(page);
    }
}
