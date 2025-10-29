package com.project.cms.complaint;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ComplaintRepository extends JpaRepository<Complaint, UUID> {

    @Query("select c from Complaint c " +
            "where (:status is null or c.status = :status) " +
            "and (:category is null or c.category = :category)")
    Page<Complaint> findAllByFilters(@Param("status") ComplaintStatus status,
                                     @Param("category") String category,
                                     Pageable pageable);

    @Query("select c from Complaint c " +
            "where c.reporter.email = :email " +
            "and (:status is null or c.status = :status) " +
            "and (:category is null or c.category = :category)")
    Page<Complaint> findByReporterEmailAndFilters(@Param("email") String email,
                                                  @Param("status") ComplaintStatus status,
                                                  @Param("category") String category,
                                                  Pageable pageable);

    @Query("select c from Complaint c where c.id = :id and c.reporter.email = :email")
    Optional<Complaint> findByIdForReporter(@Param("id") UUID id, @Param("email") String email);

    Page<Complaint> findByAssignedToIsNull(Pageable pageable);
    Page<Complaint> findByAssignedToIsNullAndStatus(ComplaintStatus status, Pageable pageable);
    Page<Complaint> findByAssignedToIsNullAndCategory(String category, Pageable pageable);
    Page<Complaint> findByAssignedToIsNullAndStatusAndCategory(ComplaintStatus status, String category, Pageable pageable);

    @Query("select c from Complaint c " +
            "where c.assignedTo.email = :email " +
            "and (:status is null or c.status = :status) " +
            "and (:category is null or c.category = :category)")
    Page<Complaint> findByAssigneeEmailAndFilters(@Param("email") String email,
                                                  @Param("status") ComplaintStatus status,
                                                  @Param("category") String category,
                                                  Pageable pageable);
}
