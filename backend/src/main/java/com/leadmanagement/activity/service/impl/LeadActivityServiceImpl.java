package com.leadmanagement.activity.service.impl;

import com.leadmanagement.activity.ActivityResponse;
import com.leadmanagement.activity.CreateActivityRequest;
import com.leadmanagement.activity.LeadActivity;
import com.leadmanagement.activity.LeadActivityRepository;
import com.leadmanagement.activity.service.LeadActivityService;
import com.leadmanagement.lead.Lead;
import com.leadmanagement.lead.service.LeadAccessService;
import com.leadmanagement.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LeadActivityServiceImpl implements LeadActivityService {

    private final LeadActivityRepository activityRepository;
    private final LeadAccessService leadAccessService;

    public LeadActivityServiceImpl(
            LeadActivityRepository activityRepository,
            LeadAccessService leadAccessService
    ) {
        this.activityRepository = activityRepository;
        this.leadAccessService = leadAccessService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityResponse> list(User currentUser, Long leadId) {
        leadAccessService.requireVisible(currentUser, leadId);
        return activityRepository.findByLeadIdOrderByOccurredAtDesc(leadId)
                .stream()
                .map(ActivityResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public ActivityResponse create(User currentUser, Long leadId, CreateActivityRequest request) {
        Lead lead = leadAccessService.requireEditable(currentUser, leadId);

        LeadActivity activity = new LeadActivity();
        activity.setLead(lead);
        activity.setUser(currentUser);
        activity.setActivityType(request.type());
        activity.setSubject(request.subject().trim());
        activity.setDetails(normalize(request.details()));
        activity.setOccurredAt(request.occurredAt());

        return ActivityResponse.from(activityRepository.save(activity));
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
