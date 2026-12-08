package com.directagent.dsa.service;

import com.directagent.dsa.dto.AgentCommissionSummaryResponse;
import com.directagent.dsa.dto.DashboardStatsResponse;
import com.directagent.dsa.dto.LoanApplicationResponse;
import com.directagent.dsa.entity.*;
import com.directagent.dsa.repository.*;
import com.directagent.dsa.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Aggregates statistics, chart series, and reporting summaries for dashboards.
 */
@Service
public class DashboardService {

    private final AgentRepository agentRepository;
    private final CustomerRepository customerRepository;
    private final LoanProductRepository loanProductRepository;
    private final LoanApplicationRepository applicationRepository;
    private final CommissionRepository commissionRepository;
    private final LoanApplicationService applicationService;
    private final CommissionService commissionService;

    public DashboardService(
            AgentRepository agentRepository,
            CustomerRepository customerRepository,
            LoanProductRepository loanProductRepository,
            LoanApplicationRepository applicationRepository,
            CommissionRepository commissionRepository,
            LoanApplicationService applicationService,
            CommissionService commissionService
    ) {
        this.agentRepository = agentRepository;
        this.customerRepository = customerRepository;
        this.loanProductRepository = loanProductRepository;
        this.applicationRepository = applicationRepository;
        this.commissionRepository = commissionRepository;
        this.applicationService = applicationService;
        this.commissionService = commissionService;
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse getAdminDashboardStats() {
        List<LoanApplication> allApps = applicationRepository.searchApplications(null, null, null, null, null);
        DashboardStatsResponse stats = buildStatsFromApplications(allApps);
        stats.setTotalAgents(agentRepository.count());
        stats.setActiveAgents(agentRepository.countByStatus(AgentStatus.ACTIVE));
        stats.setTotalCustomers(customerRepository.count());
        stats.setTotalLoanProducts(loanProductRepository.count());

        BigDecimal pendingComm = commissionRepository.sumCommissionAmountByStatus(CommissionStatus.PENDING);
        BigDecimal paidComm = commissionRepository.sumCommissionAmountByStatus(CommissionStatus.PAID);
        stats.setPendingCommissionAmount(pendingComm);
        stats.setPaidCommissionAmount(paidComm);
        stats.setTotalCommissionAmount(pendingComm.add(paidComm));
        return stats;
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse getAgentDashboardStats(Long agentId) {
        List<LoanApplication> agentApps = applicationRepository.searchApplications(null, null, agentId, null, null);
        DashboardStatsResponse stats = buildStatsFromApplications(agentApps);
        stats.setTotalAgents(1);
        stats.setActiveAgents(1);
        stats.setTotalCustomers(customerRepository.countByAgentId(agentId));
        stats.setTotalLoanProducts(loanProductRepository.findByActiveTrueOrderByIdAsc().size());

        BigDecimal pendingComm = commissionRepository.sumCommissionAmountByAgentAndStatus(agentId, CommissionStatus.PENDING);
        BigDecimal paidComm = commissionRepository.sumCommissionAmountByAgentAndStatus(agentId, CommissionStatus.PAID);
        stats.setPendingCommissionAmount(pendingComm);
        stats.setPaidCommissionAmount(paidComm);
        stats.setTotalCommissionAmount(pendingComm.add(paidComm));
        return stats;
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse getCustomerDashboardStats(Long customerId) {
        List<LoanApplication> customerApps = applicationRepository.searchApplications(null, null, null, null, customerId);
        DashboardStatsResponse stats = buildStatsFromApplications(customerApps);
        stats.setTotalCustomers(1);
        stats.setTotalLoanProducts(loanProductRepository.findByActiveTrueOrderByIdAsc().size());
        stats.setPendingCommissionAmount(BigDecimal.ZERO);
        stats.setPaidCommissionAmount(BigDecimal.ZERO);
        stats.setTotalCommissionAmount(BigDecimal.ZERO);
        return stats;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getAdminReportSummary(UserPrincipal currentUser) {
        DashboardStatsResponse overview = getAdminDashboardStats();
        List<AgentCommissionSummaryResponse> agentPerformance = commissionService.getAgentCommissionSummaries(currentUser);
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("overview", overview);
        report.put("agentPerformance", agentPerformance);
        return report;
    }

    private DashboardStatsResponse buildStatsFromApplications(List<LoanApplication> apps) {
        DashboardStatsResponse stats = new DashboardStatsResponse();
        stats.setTotalApplications(apps.size());

        Map<String, Long> statusBreakdown = new LinkedHashMap<>();
        for (ApplicationStatus st : ApplicationStatus.values()) {
            statusBreakdown.put(st.name(), 0L);
        }
        Map<String, Long> productBreakdown = new LinkedHashMap<>();

        long pending = 0;
        long approved = 0;
        long disbursed = 0;
        long rejected = 0;
        BigDecimal totalRequested = BigDecimal.ZERO;
        BigDecimal totalDisbursed = BigDecimal.ZERO;

        for (LoanApplication app : apps) {
            statusBreakdown.merge(app.getStatus().name(), 1L, Long::sum);
            productBreakdown.merge(app.getLoanProduct().getLoanName(), 1L, Long::sum);
            totalRequested = totalRequested.add(app.getRequestedAmount());

            switch (app.getStatus()) {
                case SUBMITTED, UNDER_REVIEW, DOCUMENT_PENDING -> pending++;
                case APPROVED -> approved++;
                case DISBURSED -> {
                    disbursed++;
                    totalDisbursed = totalDisbursed.add(app.getRequestedAmount());
                }
                case REJECTED -> rejected++;
                case CANCELLED -> {
                }
            }
        }

        stats.setPendingApplications(pending);
        stats.setApprovedApplications(approved);
        stats.setDisbursedApplications(disbursed);
        stats.setRejectedApplications(rejected);
        stats.setTotalRequestedAmount(totalRequested);
        stats.setTotalDisbursedAmount(totalDisbursed);
        stats.setStatusBreakdown(statusBreakdown);
        stats.setProductBreakdown(productBreakdown);

        List<LoanApplicationResponse> recent = apps.stream()
                .limit(8)
                .map(applicationService::toResponse)
                .toList();
        stats.setRecentApplications(recent);
        return stats;
    }
}
