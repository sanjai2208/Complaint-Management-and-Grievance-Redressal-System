
package com.project.cms.complaint.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public class AssignmentRequest {

    @Schema(description = "Assignee user ID. If omitted, assigns to the current user")
    private UUID assigneeId;

    public UUID getAssigneeId() { return assigneeId; }
    public void setAssigneeId(UUID assigneeId) { this.assigneeId = assigneeId; }
}