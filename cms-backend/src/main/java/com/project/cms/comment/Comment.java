package com.project.cms.comment;

import com.project.cms.model.BaseEntity;
import com.project.cms.complaint.Complaint;
import com.project.cms.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "comments", indexes = {
        @Index(name = "ix_comments_complaint", columnList = "complaint_id")
})
public class Comment extends BaseEntity {

    @NotBlank
    @Size(max = 4000)
    @Column(nullable = false, length = 4000)
    private String content;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Complaint getComplaint() { return complaint; }
    public void setComplaint(Complaint complaint) { this.complaint = complaint; }
    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }
}
