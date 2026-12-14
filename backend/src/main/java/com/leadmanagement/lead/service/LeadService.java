package com.leadmanagement.lead.service;

import com.leadmanagement.common.PageResponse;
import com.leadmanagement.lead.AssignLeadRequest;
import com.leadmanagement.lead.ChangeLeadStatusRequest;
import com.leadmanagement.lead.CreateLeadRequest;
import com.leadmanagement.lead.LeadResponse;
import com.leadmanagement.lead.LeadSource;
import com.leadmanagement.lead.LeadStatus;
import com.leadmanagement.lead.LeadSummaryResponse;
import com.leadmanagement.lead.UpdateLeadRequest;
import com.leadmanagement.user.User;

public interface LeadService {

    PageResponse<LeadSummaryResponse> list(
            User currentUser,
            int page,
            int size,
            LeadStatus status,
            LeadSource source,
            Long assignedToId,
            String search
    );

    LeadResponse get(User currentUser, Long id);

    LeadResponse create(User currentUser, CreateLeadRequest request);

    LeadResponse update(User currentUser, Long id, UpdateLeadRequest request);

    LeadResponse changeStatus(User currentUser, Long id, ChangeLeadStatusRequest request);

    LeadResponse assign(User currentUser, Long id, AssignLeadRequest request);

    void delete(User currentUser, Long id);
}
