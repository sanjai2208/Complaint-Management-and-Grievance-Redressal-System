package com.project.cms.attachment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttachmentRepository extends JpaRepository<Attachment, UUID> {
    Optional<Attachment> findById(UUID id);

    // fetch complaint to safely read complaintId during mapping
    @EntityGraph(attributePaths = {"complaint"})
    List<Attachment> findByComplaintIdOrderByCreatedAtAsc(UUID complaintId);
}
