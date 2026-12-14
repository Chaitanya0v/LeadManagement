package com.leadmanagement.followup.service.impl;

import com.leadmanagement.common.BadRequestException;
import com.leadmanagement.common.PageResponse;
import com.leadmanagement.common.ResourceNotFoundException;
import com.leadmanagement.followup.CreateFollowUpRequest;
import com.leadmanagement.followup.FollowUp;
import com.leadmanagement.followup.FollowUpRepository;
import com.leadmanagement.followup.FollowUpResponse;
import com.leadmanagement.followup.FollowUpStatus;
import com.leadmanagement.followup.UpdateFollowUpRequest;
import com.leadmanagement.followup.service.FollowUpService;
import com.leadmanagement.lead.Lead;
import com.leadmanagement.lead.service.LeadAccessService;
import com.leadmanagement.user.Role;
import com.leadmanagement.user.User;
import com.leadmanagement.user.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class FollowUpServiceImpl implements FollowUpService {

    private final FollowUpRepository followUpRepository;
    private final LeadAccessService leadAccessService;
    private final UserService userService;

    public FollowUpServiceImpl(
            FollowUpRepository followUpRepository,
            LeadAccessService leadAccessService,
            UserService userService
    ) {
        this.followUpRepository = followUpRepository;
        this.leadAccessService = leadAccessService;
        this.userService = userService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FollowUpResponse> listForLead(User currentUser, Long leadId) {
        leadAccessService.requireVisible(currentUser, leadId);
        return followUpRepository.findByLeadIdOrderByDueAtAsc(leadId)
                .stream()
                .map(FollowUpResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public FollowUpResponse create(User currentUser, Long leadId, CreateFollowUpRequest request) {
        if (request.dueAt().isBefore(LocalDateTime.now(ZoneOffset.UTC))) {
            throw new BadRequestException("Due date must be in the future");
        }

        Lead lead = leadAccessService.requireEditable(currentUser, leadId);

        User assignedTo;
        if (currentUser.getRole() == Role.SALES_REP) {
            assignedTo = currentUser;
        } else if (request.assignedToId() != null) {
            assignedTo = userService.requireActiveById(request.assignedToId());
        } else {
            assignedTo = currentUser;
        }

        FollowUp followUp = new FollowUp();
        followUp.setLead(lead);
        followUp.setAssignedTo(assignedTo);
        followUp.setCreatedBy(currentUser);
        followUp.setTitle(request.title().trim());
        followUp.setNotes(normalize(request.notes()));
        followUp.setDueAt(request.dueAt());
        followUp.setStatus(FollowUpStatus.PENDING);

        return FollowUpResponse.from(followUpRepository.save(followUp));
    }

    @Override
    @Transactional
    public FollowUpResponse update(User currentUser, Long id, UpdateFollowUpRequest request) {
        FollowUp followUp = requireFollowUp(id);
        leadAccessService.assertCanEdit(currentUser, followUp.getLead());

        if (request.title() != null) {
            String title = request.title().trim();
            if (title.isEmpty()) {
                throw new BadRequestException("Title cannot be blank");
            }
            followUp.setTitle(title);
        }

        if (request.notes() != null) {
            followUp.setNotes(normalize(request.notes()));
        }

        if (request.dueAt() != null) {
            if (request.dueAt().isBefore(LocalDateTime.now(ZoneOffset.UTC))) {
                throw new BadRequestException("Due date must be in the future");
            }
            followUp.setDueAt(request.dueAt());
        }

        if (request.status() != null) {
            followUp.setStatus(request.status());
            if (request.status() == FollowUpStatus.COMPLETED) {
                followUp.setCompletedAt(LocalDateTime.now(ZoneOffset.UTC));
            } else {
                followUp.setCompletedAt(null);
            }
        }

        return FollowUpResponse.from(followUpRepository.save(followUp));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FollowUpResponse> myFollowUps(
            User currentUser,
            FollowUpStatus status,
            int page,
            int size
    ) {
        if (page < 0) {
            throw new BadRequestException("Page must be zero or greater");
        }
        if (size < 1 || size > 100) {
            throw new BadRequestException("Size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "dueAt"));
        Page<FollowUp> followUps = followUpRepository.findByAssignedToIdAndStatus(
                currentUser.getId(),
                status,
                pageable
        );
        return PageResponse.from(followUps.map(FollowUpResponse::from));
    }

    private FollowUp requireFollowUp(Long id) {
        return followUpRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Follow-up not found"));
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
