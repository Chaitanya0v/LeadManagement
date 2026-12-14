package com.leadmanagement.followup;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface FollowUpRepository extends JpaRepository<FollowUp, Long> {

    List<FollowUp> findByLeadIdOrderByDueAtAsc(Long leadId);

    Page<FollowUp> findByAssignedToIdAndStatus(Long assignedToId, FollowUpStatus status, Pageable pageable);

    long countByAssignedToIdAndStatusAndDueAtBefore(Long assignedToId, FollowUpStatus status, LocalDateTime cutoff);

    long countByStatusAndDueAtBefore(FollowUpStatus status, LocalDateTime cutoff);
}
