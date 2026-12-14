package com.leadmanagement.activity;

import com.leadmanagement.activity.service.LeadActivityService;
import com.leadmanagement.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api/leads/{leadId}/activities")
public class LeadActivityController {

    private final LeadActivityService activityService;

    public LeadActivityController(LeadActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    public List<ActivityResponse> list(
            @AuthenticationPrincipal User currentUser,
            @PathVariable @Positive Long leadId
    ) {
        return activityService.list(currentUser, leadId);
    }

    @PostMapping
    public ResponseEntity<ActivityResponse> create(
            @AuthenticationPrincipal User currentUser,
            @PathVariable @Positive Long leadId,
            @Valid @RequestBody CreateActivityRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(activityService.create(currentUser, leadId, request));
    }
}
