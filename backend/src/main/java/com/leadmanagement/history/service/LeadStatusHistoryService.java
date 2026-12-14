package com.leadmanagement.history.service;

import com.leadmanagement.history.StatusHistoryResponse;
import com.leadmanagement.lead.Lead;
import com.leadmanagement.lead.LeadStatus;
import com.leadmanagement.user.User;

import java.util.List;

public interface LeadStatusHistoryService {

    void record(Lead lead, User changedBy, LeadStatus oldStatus, LeadStatus newStatus, String note);

    List<StatusHistoryResponse> list(User currentUser, Long leadId);
}
