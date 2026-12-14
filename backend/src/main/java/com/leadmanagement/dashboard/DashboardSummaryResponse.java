package com.leadmanagement.dashboard;

import java.math.BigDecimal;
import java.util.Map;

public record DashboardSummaryResponse(
        Map<String, Long> leadsByStatus,
        BigDecimal openPipelineValue,
        long overdueFollowUps,
        long totalLeads
) {
}
