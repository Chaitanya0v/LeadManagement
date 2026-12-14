package com.leadmanagement.activity.service;

import com.leadmanagement.activity.ActivityResponse;
import com.leadmanagement.activity.CreateActivityRequest;
import com.leadmanagement.user.User;

import java.util.List;

public interface LeadActivityService {

    List<ActivityResponse> list(User currentUser, Long leadId);

    ActivityResponse create(User currentUser, Long leadId, CreateActivityRequest request);
}
