package com.leadmanagement.history;

import com.leadmanagement.history.service.LeadStatusHistoryService;
import com.leadmanagement.user.User;
import jakarta.validation.constraints.Positive;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api/leads/{leadId}/status-history")
public class LeadStatusHistoryController {

    private final LeadStatusHistoryService historyService;

    public LeadStatusHistoryController(LeadStatusHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public List<StatusHistoryResponse> list(
            @AuthenticationPrincipal User currentUser,
            @PathVariable @Positive Long leadId
    ) {
        return historyService.list(currentUser, leadId);
    }
}
