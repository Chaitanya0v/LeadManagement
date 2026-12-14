package com.leadmanagement.dashboard.service;

import com.leadmanagement.dashboard.DashboardSummaryResponse;
import com.leadmanagement.user.User;

public interface DashboardService {

    DashboardSummaryResponse summary(User currentUser);
}
