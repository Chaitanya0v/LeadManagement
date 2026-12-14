package com.leadmanagement.followup.service;

import com.leadmanagement.common.PageResponse;
import com.leadmanagement.followup.CreateFollowUpRequest;
import com.leadmanagement.followup.FollowUpResponse;
import com.leadmanagement.followup.FollowUpStatus;
import com.leadmanagement.followup.UpdateFollowUpRequest;
import com.leadmanagement.user.User;

import java.util.List;

public interface FollowUpService {

    List<FollowUpResponse> listForLead(User currentUser, Long leadId);

    FollowUpResponse create(User currentUser, Long leadId, CreateFollowUpRequest request);

    FollowUpResponse update(User currentUser, Long id, UpdateFollowUpRequest request);

    PageResponse<FollowUpResponse> myFollowUps(
            User currentUser,
            FollowUpStatus status,
            int page,
            int size
    );
}
