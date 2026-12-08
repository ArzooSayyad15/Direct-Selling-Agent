package com.directagent.dsa.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class DashboardStatsResponse {
    private long totalAgents;
    private long activeAgents;
    private long totalCustomers;
    private long totalLoanProducts;
    private long totalApplications;
    private long pendingApplications;
    private long approvedApplications;
    private long disbursedApplications;
    private long rejectedApplications;
    private BigDecimal totalDisbursedAmount;
    private BigDecimal totalRequestedAmount;
    private BigDecimal totalCommissionAmount;
    private BigDecimal pendingCommissionAmount;
    private BigDecimal paidCommissionAmount;
    private Map<String, Long> statusBreakdown;
    private Map<String, Long> productBreakdown;
    private List<LoanApplicationResponse> recentApplications;

    public long getTotalAgents() {
        return totalAgents;
    }

    public void setTotalAgents(long totalAgents) {
        this.totalAgents = totalAgents;
    }

    public long getActiveAgents() {
        return activeAgents;
    }

    public void setActiveAgents(long activeAgents) {
        this.activeAgents = activeAgents;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public long getTotalLoanProducts() {
        return totalLoanProducts;
    }

    public void setTotalLoanProducts(long totalLoanProducts) {
        this.totalLoanProducts = totalLoanProducts;
    }

    public long getTotalApplications() {
        return totalApplications;
    }

    public void setTotalApplications(long totalApplications) {
        this.totalApplications = totalApplications;
    }

    public long getPendingApplications() {
        return pendingApplications;
    }

    public void setPendingApplications(long pendingApplications) {
        this.pendingApplications = pendingApplications;
    }

    public long getApprovedApplications() {
        return approvedApplications;
    }

    public void setApprovedApplications(long approvedApplications) {
        this.approvedApplications = approvedApplications;
    }

    public long getDisbursedApplications() {
        return disbursedApplications;
    }

    public void setDisbursedApplications(long disbursedApplications) {
        this.disbursedApplications = disbursedApplications;
    }

    public long getRejectedApplications() {
        return rejectedApplications;
    }

    public void setRejectedApplications(long rejectedApplications) {
        this.rejectedApplications = rejectedApplications;
    }

    public BigDecimal getTotalDisbursedAmount() {
        return totalDisbursedAmount;
    }

    public void setTotalDisbursedAmount(BigDecimal totalDisbursedAmount) {
        this.totalDisbursedAmount = totalDisbursedAmount;
    }

    public BigDecimal getTotalRequestedAmount() {
        return totalRequestedAmount;
    }

    public void setTotalRequestedAmount(BigDecimal totalRequestedAmount) {
        this.totalRequestedAmount = totalRequestedAmount;
    }

    public BigDecimal getTotalCommissionAmount() {
        return totalCommissionAmount;
    }

    public void setTotalCommissionAmount(BigDecimal totalCommissionAmount) {
        this.totalCommissionAmount = totalCommissionAmount;
    }

    public BigDecimal getPendingCommissionAmount() {
        return pendingCommissionAmount;
    }

    public void setPendingCommissionAmount(BigDecimal pendingCommissionAmount) {
        this.pendingCommissionAmount = pendingCommissionAmount;
    }

    public BigDecimal getPaidCommissionAmount() {
        return paidCommissionAmount;
    }

    public void setPaidCommissionAmount(BigDecimal paidCommissionAmount) {
        this.paidCommissionAmount = paidCommissionAmount;
    }

    public Map<String, Long> getStatusBreakdown() {
        return statusBreakdown;
    }

    public void setStatusBreakdown(Map<String, Long> statusBreakdown) {
        this.statusBreakdown = statusBreakdown;
    }

    public Map<String, Long> getProductBreakdown() {
        return productBreakdown;
    }

    public void setProductBreakdown(Map<String, Long> productBreakdown) {
        this.productBreakdown = productBreakdown;
    }

    public List<LoanApplicationResponse> getRecentApplications() {
        return recentApplications;
    }

    public void setRecentApplications(List<LoanApplicationResponse> recentApplications) {
        this.recentApplications = recentApplications;
    }
}
