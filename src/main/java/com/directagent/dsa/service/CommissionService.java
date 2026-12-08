package com.directagent.dsa.service;

import com.directagent.dsa.dto.AgentCommissionSummaryResponse;
import com.directagent.dsa.dto.CommissionResponse;
import com.directagent.dsa.entity.*;
import com.directagent.dsa.exception.BadRequestException;
import com.directagent.dsa.exception.ResourceNotFoundException;
import com.directagent.dsa.repository.AgentRepository;
import com.directagent.dsa.repository.CommissionRepository;
import com.directagent.dsa.repository.LoanApplicationRepository;
import com.directagent.dsa.security.UserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Business service for calculating, tracking, and settling illustrative DSA agent commissions.
 */
@Service
public class CommissionService {

    private final CommissionRepository commissionRepository;
    private final LoanApplicationRepository loanApplicationRepository;
    private final AgentRepository agentRepository;

    public CommissionService(
            CommissionRepository commissionRepository,
            LoanApplicationRepository loanApplicationRepository,
            AgentRepository agentRepository
    ) {
        this.commissionRepository = commissionRepository;
        this.loanApplicationRepository = loanApplicationRepository;
        this.agentRepository = agentRepository;
    }

    @Transactional
    public CommissionResponse calculateOrGetForApplication(Long applicationId) {
        LoanApplication app = loanApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found with ID: " + applicationId));
        return toResponse(ensureCommissionForApplication(app));
    }

    @Transactional
    public Commission ensureCommissionForApplication(LoanApplication app) {
        if (app.getAgent() == null) {
            throw new BadRequestException("Cannot calculate commission without an assigned agent");
        }
        if (app.getStatus() != ApplicationStatus.APPROVED && app.getStatus() != ApplicationStatus.DISBURSED) {
            throw new BadRequestException("Commission is only generated for APPROVED or DISBURSED applications");
        }

        Optional<Commission> existing = commissionRepository.findByLoanApplicationId(app.getId());
        if (existing.isPresent()) {
            return existing.get();
        }

        Agent agent = app.getAgent();
        BigDecimal rate = agent.getCommissionRate() != null
                ? agent.getCommissionRate()
                : app.getLoanProduct().getCommissionPercentage();
        if (rate == null) {
            rate = new BigDecimal("1.50");
        }

        BigDecimal commissionAmount = app.getRequestedAmount()
                .multiply(rate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        Commission commission = new Commission();
        commission.setLoanApplication(app);
        commission.setAgent(agent);
        commission.setLoanAmount(app.getRequestedAmount());
        commission.setCommissionPercentage(rate);
        commission.setCommissionAmount(commissionAmount);
        commission.setStatus(CommissionStatus.PENDING);
        commission.setRemarks("Illustrative DSA commission calculated on " + app.getStatus().name() + " application");
        commission.setCalculatedAt(LocalDateTime.now());

        return commissionRepository.save(commission);
    }

    @Transactional(readOnly = true)
    public List<CommissionResponse> getCommissions(Long agentId, CommissionStatus status, UserPrincipal currentUser) {
        List<Commission> list;
        if (currentUser.getRole() == Role.AGENT) {
            list = commissionRepository.findByAgentIdWithDetails(currentUser.getId());
        } else if (agentId != null) {
            list = commissionRepository.findByAgentIdWithDetails(agentId);
        } else {
            list = commissionRepository.findAllWithDetails();
        }

        return list.stream()
                .filter(c -> status == null || c.getStatus() == status)
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CommissionResponse getCommissionById(Long id, UserPrincipal currentUser) {
        Commission commission = commissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commission record not found with ID: " + id));
        if (currentUser.getRole() == Role.AGENT && !commission.getAgent().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Agents can only view their own commission records");
        }
        return toResponse(commission);
    }

    @Transactional
    public CommissionResponse markAsPaid(Long id, String remarks) {
        Commission commission = commissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commission record not found with ID: " + id));

        if (commission.getStatus() == CommissionStatus.PAID) {
            return toResponse(commission);
        }

        commission.setStatus(CommissionStatus.PAID);
        commission.setPaidAt(LocalDateTime.now());
        if (remarks != null && !remarks.isBlank()) {
            commission.setRemarks(remarks.trim());
        }
        return toResponse(commissionRepository.save(commission));
    }

    @Transactional(readOnly = true)
    public List<AgentCommissionSummaryResponse> getAgentCommissionSummaries(UserPrincipal currentUser) {
        List<Agent> agents;
        if (currentUser.getRole() == Role.AGENT) {
            agents = List.of(agentRepository.findById(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agent not found")));
        } else {
            agents = agentRepository.findAll();
        }

        return agents.stream().map(agent -> {
            AgentCommissionSummaryResponse summary = new AgentCommissionSummaryResponse();
            summary.setAgentId(agent.getId());
            summary.setAgentCode(agent.getAgentCode());
            summary.setAgentName(agent.getFullName());
            summary.setBranchName(agent.getBranchName());
            summary.setTotalApplications(loanApplicationRepository.countByAgentId(agent.getId()));
            long approvedCount = loanApplicationRepository.countByAgentIdAndStatus(agent.getId(), ApplicationStatus.APPROVED)
                    + loanApplicationRepository.countByAgentIdAndStatus(agent.getId(), ApplicationStatus.DISBURSED);
            summary.setApprovedOrDisbursedCount(approvedCount);
            summary.setTotalCommissionAmount(commissionRepository.sumCommissionAmountByAgent(agent.getId()));
            summary.setPendingCommissionAmount(commissionRepository.sumCommissionAmountByAgentAndStatus(agent.getId(), CommissionStatus.PENDING));
            summary.setPaidCommissionAmount(commissionRepository.sumCommissionAmountByAgentAndStatus(agent.getId(), CommissionStatus.PAID));
            return summary;
        }).toList();
    }

    public CommissionResponse toResponse(Commission c) {
        CommissionResponse dto = new CommissionResponse();
        dto.setId(c.getId());
        dto.setLoanApplicationId(c.getLoanApplication().getId());
        dto.setApplicationNumber(c.getLoanApplication().getApplicationNumber());
        dto.setCustomerName(c.getLoanApplication().getCustomer().getFullName());
        dto.setLoanProductName(c.getLoanApplication().getLoanProduct().getLoanName());
        dto.setAgentId(c.getAgent().getId());
        dto.setAgentCode(c.getAgent().getAgentCode());
        dto.setAgentName(c.getAgent().getFullName());
        dto.setLoanAmount(c.getLoanAmount());
        dto.setCommissionPercentage(c.getCommissionPercentage());
        dto.setCommissionAmount(c.getCommissionAmount());
        dto.setStatus(c.getStatus());
        dto.setRemarks(c.getRemarks());
        dto.setCalculatedAt(c.getCalculatedAt());
        dto.setPaidAt(c.getPaidAt());
        return dto;
    }
}
