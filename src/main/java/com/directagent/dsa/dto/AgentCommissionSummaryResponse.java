package com.directagent.dsa.dto;

import java.math.BigDecimal;

public class AgentCommissionSummaryResponse {
    private Long agentId;
    private String agentCode;
    private String agentName;
    private String branchName;
    private long totalApplications;
    private long approvedOrDisbursedCount;
    private BigDecimal totalCommissionAmount;
    private BigDecimal pendingCommissionAmount;
    private BigDecimal paidCommissionAmount;

    public Long getAgentId() {
        return agentId;
    }

    public void setAgentId(Long agentId) {
        this.agentId = agentId;
    }

    public String getAgentCode() {
        return agentCode;
    }

    public void setAgentCode(String agentCode) {
        this.agentCode = agentCode;
    }

    public String getAgentName() {
        return agentName;
    }

    public void setAgentName(String agentName) {
        this.agentName = agentName;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public long getTotalApplications() {
        return totalApplications;
    }

    public void setTotalApplications(long totalApplications) {
        this.totalApplications = totalApplications;
    }

    public long getApprovedOrDisbursedCount() {
        return approvedOrDisbursedCount;
    }

    public void setApprovedOrDisbursedCount(long approvedOrDisbursedCount) {
        this.approvedOrDisbursedCount = approvedOrDisbursedCount;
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
}
