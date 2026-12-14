package com.leadmanagement.lead;

import com.leadmanagement.common.PageResponse;
import com.leadmanagement.lead.service.LeadService;
import com.leadmanagement.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@Validated
@RequestMapping("/api/leads")
public class LeadController {

    private final LeadService leadService;

    public LeadController(LeadService leadService) {
        this.leadService = leadService;
    }

    @GetMapping
    public PageResponse<LeadSummaryResponse> list(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(required = false) LeadStatus status,
            @RequestParam(required = false) LeadSource source,
            @RequestParam(required = false) @Positive Long assignedTo,
            @RequestParam(required = false) @Size(max = 150) String q
    ) {
        return leadService.list(currentUser, page, size, status, source, assignedTo, q);
    }

    @PostMapping
    public ResponseEntity<LeadResponse> create(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody CreateLeadRequest request
    ) {
        LeadResponse response = leadService.create(currentUser, request);
        return ResponseEntity
                .created(URI.create("/api/leads/" + response.id()))
                .body(response);
    }

    @GetMapping("/{id}")
    public LeadResponse get(
            @AuthenticationPrincipal User currentUser,
            @PathVariable @Positive Long id
    ) {
        return leadService.get(currentUser, id);
    }

    @PutMapping("/{id}")
    public LeadResponse update(
            @AuthenticationPrincipal User currentUser,
            @PathVariable @Positive Long id,
            @Valid @RequestBody UpdateLeadRequest request
    ) {
        return leadService.update(currentUser, id, request);
    }

    @PatchMapping("/{id}/status")
    public LeadResponse changeStatus(
            @AuthenticationPrincipal User currentUser,
            @PathVariable @Positive Long id,
            @Valid @RequestBody ChangeLeadStatusRequest request
    ) {
        return leadService.changeStatus(currentUser, id, request);
    }

    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public LeadResponse assign(
            @AuthenticationPrincipal User currentUser,
            @PathVariable @Positive Long id,
            @Valid @RequestBody AssignLeadRequest request
    ) {
        return leadService.assign(currentUser, id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal User currentUser,
            @PathVariable @Positive Long id
    ) {
        leadService.delete(currentUser, id);
        return ResponseEntity.noContent().build();
    }
}
