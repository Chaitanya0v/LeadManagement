package com.leadmanagement.lead;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

public interface LeadRepository extends JpaRepository<Lead, Long>, JpaSpecificationExecutor<Lead> {

    @Query("select l.status, count(l) from Lead l group by l.status")
    List<Object[]> countGroupedByStatus();

    @Query("select l.status, count(l) from Lead l where l.assignedTo.id = :userId group by l.status")
    List<Object[]> countGroupedByStatusForUser(@Param("userId") Long userId);

    @Query("select sum(l.estimatedValue) from Lead l where l.status not in :closedStatuses")
    BigDecimal sumOpenPipelineValue(@Param("closedStatuses") Collection<LeadStatus> closedStatuses);

    @Query("select sum(l.estimatedValue) from Lead l where l.assignedTo.id = :userId and l.status not in :closedStatuses")
    BigDecimal sumOpenPipelineValueForUser(
            @Param("userId") Long userId,
            @Param("closedStatuses") Collection<LeadStatus> closedStatuses
    );
}
