package com.leadmanagement.lead.service.impl;

import com.leadmanagement.common.BadRequestException;
import com.leadmanagement.common.PageResponse;
import com.leadmanagement.history.service.LeadStatusHistoryService;
import com.leadmanagement.lead.AssignLeadRequest;
import com.leadmanagement.lead.ChangeLeadStatusRequest;
import com.leadmanagement.lead.CreateLeadRequest;
import com.leadmanagement.lead.Lead;
import com.leadmanagement.lead.LeadRepository;
import com.leadmanagement.lead.LeadResponse;
import com.leadmanagement.lead.LeadSource;
import com.leadmanagement.lead.LeadSpecifications;
import com.leadmanagement.lead.LeadStatus;
import com.leadmanagement.lead.LeadSummaryResponse;
import com.leadmanagement.lead.UpdateLeadRequest;
import com.leadmanagement.lead.service.LeadAccessService;
import com.leadmanagement.lead.service.LeadService;
import com.leadmanagement.user.Role;
import com.leadmanagement.user.User;
import com.leadmanagement.user.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class LeadServiceImpl implements LeadService {

    private final LeadRepository leadRepository;
    private final LeadAccessService leadAccessService;
    private final LeadStatusHistoryService historyService;
    private final UserService userService;

    public LeadServiceImpl(
            LeadRepository leadRepository,
            LeadAccessService leadAccessService,
            LeadStatusHistoryService historyService,
            UserService userService
    ) {
        this.leadRepository = leadRepository;
        this.leadAccessService = leadAccessService;
        this.historyService = historyService;
        this.userService = userService;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LeadSummaryResponse> list(
            User currentUser,
            int page,
            int size,
            LeadStatus status,
            LeadSource source,
            Long assignedToId,
            String search
    ) {
        if (page < 0) {
            throw new BadRequestException("Page must be zero or greater");
        }
        if (size < 1 || size > 100) {
            throw new BadRequestException("Size must be between 1 and 100");
        }

        Long restrictToUserId = currentUser.getRole() == Role.SALES_REP ? currentUser.getId() : null;
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Specification<Lead> specification = LeadSpecifications.withFilters(
                assignedToId,
                status,
                source,
                search,
                restrictToUserId
        );

        Page<Lead> leads = leadRepository.findAll(specification, pageable);
        return PageResponse.from(leads.map(LeadSummaryResponse::from));
    }

    @Override
    @Transactional(readOnly = true)
    public LeadResponse get(User currentUser, Long id) {
        Lead lead = leadAccessService.requireVisible(currentUser, id);
        return LeadResponse.from(lead);
    }

    @Override
    @Transactional
    public LeadResponse create(User currentUser, CreateLeadRequest request) {
        validateContact(request.email(), request.phone());

        Lead lead = new Lead();
        applyFields(
                lead,
                request.firstName(),
                request.lastName(),
                request.email(),
                request.phone(),
                request.companyName(),
                request.jobTitle(),
                request.estimatedValue(),
                request.requirements()
        );
        lead.setSource(request.source() == null ? LeadSource.OTHER : request.source());
        lead.setStatus(LeadStatus.NEW);
        lead.setCreatedBy(currentUser);

        if (currentUser.getRole() == Role.SALES_REP) {
            lead.setAssignedTo(currentUser);
        } else if (request.assignedToId() != null) {
            lead.setAssignedTo(userService.requireActiveById(request.assignedToId()));
        }

        Lead saved = leadRepository.save(lead);
        historyService.record(saved, currentUser, null, LeadStatus.NEW, "Lead created");
        return LeadResponse.from(saved);
    }

    @Override
    @Transactional
    public LeadResponse update(User currentUser, Long id, UpdateLeadRequest request) {
        Lead lead = leadAccessService.requireEditable(currentUser, id);
        validateContact(request.email(), request.phone());

        applyFields(
                lead,
                request.firstName(),
                request.lastName(),
                request.email(),
                request.phone(),
                request.companyName(),
                request.jobTitle(),
                request.estimatedValue(),
                request.requirements()
        );
        if (request.source() != null) {
            lead.setSource(request.source());
        }

        return LeadResponse.from(leadRepository.save(lead));
    }

    @Override
    @Transactional
    public LeadResponse changeStatus(User currentUser, Long id, ChangeLeadStatusRequest request) {
        Lead lead = leadAccessService.requireEditable(currentUser, id);
        LeadStatus oldStatus = lead.getStatus();

        if (oldStatus == request.status()) {
            return LeadResponse.from(lead);
        }

        lead.setStatus(request.status());
        Lead saved = leadRepository.save(lead);
        historyService.record(saved, currentUser, oldStatus, request.status(), request.note());
        return LeadResponse.from(saved);
    }

    @Override
    @Transactional
    public LeadResponse assign(User currentUser, Long id, AssignLeadRequest request) {
        leadAccessService.assertCanManage(currentUser);
        Lead lead = leadAccessService.requireLead(id);

        if (request.assignedToId() == null) {
            lead.setAssignedTo(null);
        } else {
            lead.setAssignedTo(userService.requireActiveById(request.assignedToId()));
        }

        return LeadResponse.from(leadRepository.save(lead));
    }

    @Override
    @Transactional
    public void delete(User currentUser, Long id) {
        leadAccessService.assertCanManage(currentUser);
        Lead lead = leadAccessService.requireLead(id);
        leadRepository.delete(lead);
    }

    private void applyFields(
            Lead lead,
            String firstName,
            String lastName,
            String email,
            String phone,
            String companyName,
            String jobTitle,
            java.math.BigDecimal estimatedValue,
            String requirements
    ) {
        lead.setFirstName(firstName.trim());
        lead.setLastName(normalize(lastName));
        lead.setEmail(normalizeEmail(email));
        lead.setPhone(normalize(phone));
        lead.setCompanyName(normalize(companyName));
        lead.setJobTitle(normalize(jobTitle));
        lead.setEstimatedValue(estimatedValue);
        lead.setRequirements(normalize(requirements));
    }

    private void validateContact(String email, String phone) {
        boolean hasEmail = email != null && !email.isBlank();
        boolean hasPhone = phone != null && !phone.isBlank();
        if (!hasEmail && !hasPhone) {
            throw new BadRequestException("A lead must have an email or phone");
        }
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizeEmail(String email) {
        String normalized = normalize(email);
        return normalized == null ? null : normalized.toLowerCase(Locale.ROOT);
    }
}
