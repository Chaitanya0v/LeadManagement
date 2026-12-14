package com.leadmanagement.lead.service.impl;

import com.leadmanagement.common.ForbiddenException;
import com.leadmanagement.common.ResourceNotFoundException;
import com.leadmanagement.lead.Lead;
import com.leadmanagement.lead.LeadRepository;
import com.leadmanagement.lead.service.LeadAccessService;
import com.leadmanagement.user.Role;
import com.leadmanagement.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeadAccessServiceImpl implements LeadAccessService {

    private final LeadRepository leadRepository;

    public LeadAccessServiceImpl(LeadRepository leadRepository) {
        this.leadRepository = leadRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Lead requireLead(Long id) {
        return leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public Lead requireVisible(User user, Long id) {
        Lead lead = requireLead(id);
        assertCanView(user, lead);
        return lead;
    }

    @Override
    @Transactional(readOnly = true)
    public Lead requireEditable(User user, Long id) {
        Lead lead = requireLead(id);
        assertCanEdit(user, lead);
        return lead;
    }

    @Override
    public void assertCanView(User user, Lead lead) {
        if (user.getRole() == Role.SALES_REP && !isAssignedTo(lead, user)) {
            throw new ForbiddenException("You can only access leads assigned to you");
        }
    }

    @Override
    public void assertCanEdit(User user, Lead lead) {
        assertCanView(user, lead);
    }

    @Override
    public void assertCanManage(User user) {
        if (user.getRole() == Role.SALES_REP) {
            throw new ForbiddenException("Only administrators and managers can perform this action");
        }
    }

    private boolean isAssignedTo(Lead lead, User user) {
        return lead.getAssignedTo() != null && lead.getAssignedTo().getId().equals(user.getId());
    }
}
