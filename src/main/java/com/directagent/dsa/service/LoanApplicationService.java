package com.directagent.dsa.service;

import com.directagent.dsa.dto.ApplicationStatusUpdateRequest;
import com.directagent.dsa.dto.LoanApplicationRequest;
import com.directagent.dsa.dto.LoanApplicationResponse;
import com.directagent.dsa.entity.*;
import com.directagent.dsa.exception.BadRequestException;
import com.directagent.dsa.exception.ResourceNotFoundException;
import com.directagent.dsa.repository.AgentRepository;
import com.directagent.dsa.repository.CustomerRepository;
import com.directagent.dsa.repository.LoanApplicationRepository;
import com.directagent.dsa.repository.LoanProductRepository;
import com.directagent.dsa.security.UserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.UUID;

/**
 * Business service for loan application lifecycle, EMI estimation, assignment, and status transitions.
 */
@Service
public class LoanApplicationService {

    private final LoanApplicationRepository applicationRepository;
    private final CustomerRepository customerRepository;
    private final AgentRepository agentRepository;
    private final LoanProductRepository productRepository;
    private final CommissionService commissionService;

    public LoanApplicationService(
            LoanApplicationRepository applicationRepository,
            CustomerRepository customerRepository,
            AgentRepository agentRepository,
            LoanProductRepository productRepository,
            CommissionService commissionService
    ) {
        this.applicationRepository = applicationRepository;
        this.customerRepository = customerRepository;
        this.agentRepository = agentRepository;
        this.productRepository = productRepository;
        this.commissionService = commissionService;
    }

    @Transactional
    public LoanApplicationResponse createApplication(LoanApplicationRequest request, UserPrincipal currentUser) {
        Long customerId = request.getCustomerId();
        if (currentUser.getRole() == Role.CUSTOMER) {
            if (!currentUser.getId().equals(customerId)) {
                throw new AccessDeniedException("Customers can only submit applications for themselves");
            }
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));

        LoanProduct product = productRepository.findById(request.getLoanProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan product not found with ID: " + request.getLoanProductId()));

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new BadRequestException("Selected loan product is currently inactive");
        }

        validateAmountAndTenure(request.getRequestedAmount(), request.getTenureMonths(), product);

        Agent agent = resolveAgentForCreation(request.getAgentId(), customer, currentUser);

        LoanApplication app = new LoanApplication();
        app.setApplicationNumber(generateUniqueApplicationNumber());
        app.setCustomer(customer);
        app.setAgent(agent);
        app.setLoanProduct(product);
        app.setRequestedAmount(request.getRequestedAmount());
        app.setTenureMonths(request.getTenureMonths());
        app.setInterestRate(product.getInterestRate());
        app.setEstimatedEmi(calculateMonthlyEmi(request.getRequestedAmount(), product.getInterestRate(), request.getTenureMonths()));
        app.setPurpose(trimOrNull(request.getPurpose()));
        app.setRemarks(trimOrNull(request.getRemarks()));
        app.setStatus(ApplicationStatus.SUBMITTED);
        app.setAppliedDate(LocalDate.now());

        return toResponse(applicationRepository.save(app));
    }

    @Transactional(readOnly = true)
    public List<LoanApplicationResponse> searchApplications(
            String keyword,
            ApplicationStatus status,
            Long agentId,
            Long productId,
            Long customerId,
            UserPrincipal currentUser
    ) {
        Long effectiveAgentId = agentId;
        Long effectiveCustomerId = customerId;

        if (currentUser.getRole() == Role.AGENT) {
            effectiveAgentId = currentUser.getId();
        } else if (currentUser.getRole() == Role.CUSTOMER) {
            effectiveCustomerId = currentUser.getId();
        }

        return applicationRepository.searchApplications(keyword, status, effectiveAgentId, productId, effectiveCustomerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LoanApplicationResponse getApplicationById(Long id, UserPrincipal currentUser) {
        LoanApplication app = findApplicationOrThrow(id);
        enforceApplicationReadAccess(app, currentUser);
        return toResponse(app);
    }

    @Transactional
    public LoanApplicationResponse updateApplication(Long id, LoanApplicationRequest request, UserPrincipal currentUser) {
        LoanApplication app = findApplicationOrThrow(id);
        enforceApplicationWriteAccess(app, currentUser);

        if (app.getStatus() == ApplicationStatus.DISBURSED || app.getStatus() == ApplicationStatus.REJECTED) {
            throw new BadRequestException("Cannot edit a loan application in " + app.getStatus() + " status");
        }

        LoanProduct product = productRepository.findById(request.getLoanProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan product not found with ID: " + request.getLoanProductId()));

        validateAmountAndTenure(request.getRequestedAmount(), request.getTenureMonths(), product);

        app.setLoanProduct(product);
        app.setRequestedAmount(request.getRequestedAmount());
        app.setTenureMonths(request.getTenureMonths());
        app.setInterestRate(product.getInterestRate());
        app.setEstimatedEmi(calculateMonthlyEmi(request.getRequestedAmount(), product.getInterestRate(), request.getTenureMonths()));
        app.setPurpose(trimOrNull(request.getPurpose()));
        if (request.getRemarks() != null) {
            app.setRemarks(trimOrNull(request.getRemarks()));
        }

        if (currentUser.getRole() == Role.ADMIN && request.getAgentId() != null) {
            Agent agent = agentRepository.findById(request.getAgentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agent not found with ID: " + request.getAgentId()));
            app.setAgent(agent);
        }

        return toResponse(applicationRepository.save(app));
    }

    @Transactional
    public LoanApplicationResponse updateApplicationStatus(
            Long id,
            ApplicationStatusUpdateRequest request,
            UserPrincipal currentUser
    ) {
        LoanApplication app = findApplicationOrThrow(id);
        enforceApplicationStatusAccess(app, request.getStatus(), currentUser);

        if (request.getAgentId() != null && currentUser.getRole() == Role.ADMIN) {
            Agent assignedAgent = agentRepository.findById(request.getAgentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agent not found with ID: " + request.getAgentId()));
            app.setAgent(assignedAgent);
        }

        ApplicationStatus newStatus = request.getStatus();
        app.setStatus(newStatus);
        if (request.getRemarks() != null && !request.getRemarks().isBlank()) {
            app.setRemarks(request.getRemarks().trim());
        }

        if (newStatus == ApplicationStatus.UNDER_REVIEW
                || newStatus == ApplicationStatus.DOCUMENT_PENDING
                || newStatus == ApplicationStatus.APPROVED
                || newStatus == ApplicationStatus.REJECTED) {
            app.setReviewedDate(LocalDate.now());
        }
        if (newStatus == ApplicationStatus.DISBURSED) {
            if (app.getReviewedDate() == null) {
                app.setReviewedDate(LocalDate.now());
            }
            app.setDisbursedDate(LocalDate.now());
        }

        LoanApplication saved = applicationRepository.save(app);

        if ((newStatus == ApplicationStatus.APPROVED || newStatus == ApplicationStatus.DISBURSED)
                && saved.getAgent() != null) {
            commissionService.ensureCommissionForApplication(saved);
        }

        return toResponse(saved);
    }

    @Transactional
    public void deleteApplication(Long id) {
        LoanApplication app = findApplicationOrThrow(id);
        applicationRepository.delete(app);
    }

    public LoanApplication findApplicationOrThrow(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found with ID: " + id));
    }

    public BigDecimal calculateMonthlyEmi(BigDecimal principal, BigDecimal annualRatePercent, int tenureMonths) {
        if (principal == null || tenureMonths <= 0) {
            return BigDecimal.ZERO;
        }
        if (annualRatePercent == null || annualRatePercent.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(tenureMonths), 2, RoundingMode.HALF_UP);
        }
        double p = principal.doubleValue();
        double monthlyRate = annualRatePercent.doubleValue() / 1200.0;
        double factor = Math.pow(1.0 + monthlyRate, tenureMonths);
        double emi = (p * monthlyRate * factor) / (factor - 1.0);
        return BigDecimal.valueOf(emi).round(MathContext.DECIMAL64).setScale(2, RoundingMode.HALF_UP);
    }

    private void validateAmountAndTenure(BigDecimal amount, Integer tenure, LoanProduct product) {
        if (amount.compareTo(product.getMinAmount()) < 0 || amount.compareTo(product.getMaxAmount()) > 0) {
            throw new BadRequestException(String.format(
                    "Requested amount must be between %.2f and %.2f for %s",
                    product.getMinAmount(), product.getMaxAmount(), product.getLoanName()));
        }
        if (tenure < product.getMinTenureMonths() || tenure > product.getMaxTenureMonths()) {
            throw new BadRequestException(String.format(
                    "Tenure must be between %d and %d months for %s",
                    product.getMinTenureMonths(), product.getMaxTenureMonths(), product.getLoanName()));
        }
    }

    private Agent resolveAgentForCreation(Long requestedAgentId, Customer customer, UserPrincipal currentUser) {
        if (currentUser.getRole() == Role.AGENT) {
            return agentRepository.findById(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Logged-in agent not found"));
        }
        if (requestedAgentId != null) {
            return agentRepository.findById(requestedAgentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Agent not found with ID: " + requestedAgentId));
        }
        return customer.getAgent();
    }

    private void enforceApplicationReadAccess(LoanApplication app, UserPrincipal currentUser) {
        if (currentUser.getRole() == Role.CUSTOMER && !app.getCustomer().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Customers can only view their own loan applications");
        }
        if (currentUser.getRole() == Role.AGENT
                && (app.getAgent() == null || !app.getAgent().getId().equals(currentUser.getId()))) {
            throw new AccessDeniedException("Agents can only view loan applications assigned to them");
        }
    }

    private void enforceApplicationWriteAccess(LoanApplication app, UserPrincipal currentUser) {
        if (currentUser.getRole() == Role.CUSTOMER) {
            if (!app.getCustomer().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("Customers can only update their own applications");
            }
        } else if (currentUser.getRole() == Role.AGENT) {
            if (app.getAgent() == null || !app.getAgent().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("Agents can only update applications assigned to them");
            }
        }
    }

    private void enforceApplicationStatusAccess(
            LoanApplication app,
            ApplicationStatus targetStatus,
            UserPrincipal currentUser
    ) {
        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }
        if (currentUser.getRole() == Role.AGENT) {
            if (app.getAgent() == null || !app.getAgent().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("Agents can only update status for their assigned applications");
            }
            if (targetStatus == ApplicationStatus.APPROVED || targetStatus == ApplicationStatus.DISBURSED) {
                throw new AccessDeniedException("Only Bank Admins can mark an application as APPROVED or DISBURSED");
            }
            return;
        }
        if (currentUser.getRole() == Role.CUSTOMER) {
            if (!app.getCustomer().getId().equals(currentUser.getId()) || targetStatus != ApplicationStatus.CANCELLED) {
                throw new AccessDeniedException("Customers can only cancel their own pending loan applications");
            }
        }
    }

    public LoanApplicationResponse toResponse(LoanApplication app) {
        LoanApplicationResponse dto = new LoanApplicationResponse();
        dto.setId(app.getId());
        dto.setApplicationNumber(app.getApplicationNumber());
        dto.setCustomerId(app.getCustomer().getId());
        dto.setCustomerCode(app.getCustomer().getCustomerCode());
        dto.setCustomerName(app.getCustomer().getFullName());
        dto.setCustomerEmail(app.getCustomer().getEmail());
        dto.setCustomerPhone(app.getCustomer().getPhone());
        if (app.getAgent() != null) {
            dto.setAgentId(app.getAgent().getId());
            dto.setAgentCode(app.getAgent().getAgentCode());
            dto.setAgentName(app.getAgent().getFullName());
        }
        dto.setLoanProductId(app.getLoanProduct().getId());
        dto.setProductCode(app.getLoanProduct().getProductCode());
        dto.setLoanProductName(app.getLoanProduct().getLoanName());
        dto.setRequestedAmount(app.getRequestedAmount());
        dto.setTenureMonths(app.getTenureMonths());
        dto.setInterestRate(app.getInterestRate());
        dto.setEstimatedEmi(app.getEstimatedEmi());
        dto.setPurpose(app.getPurpose());
        dto.setStatus(app.getStatus());
        dto.setRemarks(app.getRemarks());
        dto.setAppliedDate(app.getAppliedDate());
        dto.setReviewedDate(app.getReviewedDate());
        dto.setDisbursedDate(app.getDisbursedDate());
        dto.setCreatedAt(app.getCreatedAt());
        dto.setUpdatedAt(app.getUpdatedAt());
        return dto;
    }

    private String generateUniqueApplicationNumber() {
        int year = Year.now().getValue();
        long seq = applicationRepository.count() + 1;
        String candidate = String.format("APP-%d-%04d", year, seq);
        while (applicationRepository.findByApplicationNumberIgnoreCase(candidate).isPresent()) {
            candidate = "APP-" + year + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        }
        return candidate;
    }

    private String trimOrNull(String val) {
        return val != null && !val.trim().isEmpty() ? val.trim() : null;
    }
}
