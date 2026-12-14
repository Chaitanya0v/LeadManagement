package com.leadmanagement.dashboard.service.impl;

import com.leadmanagement.dashboard.DashboardSummaryResponse;
import com.leadmanagement.dashboard.service.DashboardService;
import com.leadmanagement.followup.FollowUpRepository;
import com.leadmanagement.followup.FollowUpStatus;
import com.leadmanagement.lead.LeadRepository;
import com.leadmanagement.lead.LeadStatus;
import com.leadmanagement.user.Role;
import com.leadmanagement.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {

    private static final List<LeadStatus> CLOSED_STATUSES = List.of(LeadStatus.WON, LeadStatus.LOST);

    private final LeadRepository leadRepository;
    private final FollowUpRepository followUpRepository;

    public DashboardServiceImpl(LeadRepository leadRepository, FollowUpRepository followUpRepository) {
        this.leadRepository = leadRepository;
        this.followUpRepository = followUpRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse summary(User currentUser) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (LeadStatus status : LeadStatus.values()) {
            counts.put(status.name(), 0L);
        }

        List<Object[]> grouped = currentUser.getRole() == Role.SALES_REP
                ? leadRepository.countGroupedByStatusForUser(currentUser.getId())
                : leadRepository.countGroupedByStatus();

        for (Object[] row : grouped) {
            LeadStatus status = (LeadStatus) row[0];
            Long count = (Long) row[1];
            counts.put(status.name(), count);
        }

        long totalLeads = counts.values().stream().mapToLong(Long::longValue).sum();
        BigDecimal pipelineValue = currentUser.getRole() == Role.SALES_REP
                ? leadRepository.sumOpenPipelineValueForUser(currentUser.getId(), CLOSED_STATUSES)
                : leadRepository.sumOpenPipelineValue(CLOSED_STATUSES);
        if (pipelineValue == null) {
            pipelineValue = BigDecimal.ZERO;
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        long overdue = currentUser.getRole() == Role.SALES_REP
                ? followUpRepository.countByAssignedToIdAndStatusAndDueAtBefore(
                        currentUser.getId(),
                        FollowUpStatus.PENDING,
                        now
                )
                : followUpRepository.countByStatusAndDueAtBefore(FollowUpStatus.PENDING, now);

        return new DashboardSummaryResponse(counts, pipelineValue, overdue, totalLeads);
    }
}
