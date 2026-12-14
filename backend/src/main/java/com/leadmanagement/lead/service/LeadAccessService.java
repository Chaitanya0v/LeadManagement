package com.leadmanagement.lead.service;

import com.leadmanagement.lead.Lead;
import com.leadmanagement.user.User;

public interface LeadAccessService {

    Lead requireLead(Long id);

    Lead requireVisible(User user, Long id);

    Lead requireEditable(User user, Long id);

    void assertCanView(User user, Lead lead);

    void assertCanEdit(User user, Lead lead);

    void assertCanManage(User user);
}
