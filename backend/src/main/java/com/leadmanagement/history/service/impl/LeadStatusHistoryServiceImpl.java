package com.leadmanagement.history.service.impl;

import com.leadmanagement.history.LeadStatusHistory;
import com.leadmanagement.history.LeadStatusHistoryRepository;
import com.leadmanagement.history.StatusHistoryResponse;
import com.leadmanagement.history.service.LeadStatusHistoryService;
import com.leadmanagement.lead.Lead;
import com.leadmanagement.lead.LeadStatus;
import com.leadmanagement.lead.service.LeadAccessService;
import com.leadmanagement.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LeadStatusHistoryServiceImpl implements LeadStatusHistoryService {

    private final LeadStatusHistoryRepository historyRepository;
    private final LeadAccessService leadAccessService;

    public LeadStatusHistoryServiceImpl(
            LeadStatusHistoryRepository historyRepository,
            LeadAccessService leadAccessService
    ) {
        this.historyRepository = historyRepository;
        this.leadAccessService = leadAccessService;
    }

    @Override
    @Transactional
    public void record(Lead lead, User changedBy, LeadStatus oldStatus, LeadStatus newStatus, String note) {
        LeadStatusHistory history = new LeadStatusHistory();
        history.setLead(lead);
        history.setChangedBy(changedBy);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setNote(note);
        historyRepository.save(history);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StatusHistoryResponse> list(User currentUser, Long leadId) {
        leadAccessService.requireVisible(currentUser, leadId);
        return historyRepository.findByLeadIdOrderByChangedAtDesc(leadId)
                .stream()
                .map(StatusHistoryResponse::from)
                .toList();
    }
}
