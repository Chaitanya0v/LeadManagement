package com.leadmanagement.history;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeadStatusHistoryRepository extends JpaRepository<LeadStatusHistory, Long> {

    List<LeadStatusHistory> findByLeadIdOrderByChangedAtDesc(Long leadId);
}
