package com.project.cms.complaint.dto;

import com.project.cms.complaint.ComplaintPriority;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ComplaintCreateRequest {

    @Schema(example = "Water leakage in apartment")
    @NotBlank @Size(max = 200)
    private String subject;

    @Schema(example = "Maintenance")
    @NotBlank @Size(max = 100)
    private String category;

    @Schema(example = "HIGH")
    @NotNull
    private ComplaintPriority priority;

    @Schema(example = "Detailed description of the issue...")
    @NotBlank
    private String description;

    public String getSubject() { return subject; }
    public String getCategory() { return category; }
    public ComplaintPriority getPriority() { return priority; }
    public String getDescription() { return description; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setCategory(String category) { this.category = category; }
    public void setPriority(ComplaintPriority priority) { this.priority = priority; }
    public void setDescription(String description) { this.description = description; }
}
