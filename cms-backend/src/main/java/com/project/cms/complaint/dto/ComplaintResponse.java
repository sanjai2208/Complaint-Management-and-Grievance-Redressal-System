package com.project.cms.complaint.dto;

import com.project.cms.complaint.ComplaintPriority;
import com.project.cms.complaint.ComplaintStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ComplaintResponse {

    @Schema(format = "uuid")
    private UUID id;

    private String subject;
    private String category;
    private ComplaintPriority priority;
    private ComplaintStatus status;
    private String description;

    @Schema(format = "uuid")
    private UUID reporterId;
    private String reporterEmail;

    @Schema(format = "uuid", nullable = true)
    private UUID assignedToId;

    private Instant createdAt;
    private Instant updatedAt;


}
