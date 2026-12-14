package com.leadmanagement.followup;

import com.leadmanagement.common.PageResponse;
import com.leadmanagement.followup.service.FollowUpService;
import com.leadmanagement.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api")
public class FollowUpController {

    private final FollowUpService followUpService;

    public FollowUpController(FollowUpService followUpService) {
        this.followUpService = followUpService;
    }

    @GetMapping("/leads/{leadId}/follow-ups")
    public List<FollowUpResponse> listForLead(
            @AuthenticationPrincipal User currentUser,
            @PathVariable @Positive Long leadId
    ) {
        return followUpService.listForLead(currentUser, leadId);
    }

    @PostMapping("/leads/{leadId}/follow-ups")
    public ResponseEntity<FollowUpResponse> create(
            @AuthenticationPrincipal User currentUser,
            @PathVariable @Positive Long leadId,
            @Valid @RequestBody CreateFollowUpRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(followUpService.create(currentUser, leadId, request));
    }

    @PatchMapping("/follow-ups/{id}")
    public FollowUpResponse update(
            @AuthenticationPrincipal User currentUser,
            @PathVariable @Positive Long id,
            @Valid @RequestBody UpdateFollowUpRequest request
    ) {
        return followUpService.update(currentUser, id, request);
    }

    @GetMapping("/follow-ups/my")
    public PageResponse<FollowUpResponse> myFollowUps(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "PENDING") FollowUpStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return followUpService.myFollowUps(currentUser, status, page, size);
    }
}
