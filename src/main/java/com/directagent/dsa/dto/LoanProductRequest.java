package com.directagent.dsa.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class LoanProductRequest {

    @Size(max = 30)
    private String productCode;

    @NotBlank(message = "Loan name is required")
    @Size(max = 120)
    private String loanName;

    @NotBlank(message = "Category is required")
    @Size(max = 60)
    private String category;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Minimum amount is required")
    @DecimalMin(value = "1000.00", message = "Minimum amount must be at least 1000")
    private BigDecimal minAmount;

    @NotNull(message = "Maximum amount is required")
    @DecimalMin(value = "1000.00", message = "Maximum amount must be at least 1000")
    private BigDecimal maxAmount;

    @NotNull(message = "Interest rate is required")
    @DecimalMin(value = "1.00")
    @DecimalMax(value = "40.00")
    private BigDecimal interestRate;

    @NotNull(message = "Minimum tenure is required")
    @Min(1)
    private Integer minTenureMonths;

    @NotNull(message = "Maximum tenure is required")
    @Min(1)
    private Integer maxTenureMonths;

    @NotNull(message = "Processing fee percentage is required")
    @DecimalMin(value = "0.00")
    @DecimalMax(value = "10.00")
    private BigDecimal processingFeePercent;

    @NotBlank(message = "Eligibility criteria is required")
    private String eligibilityCriteria;

    @DecimalMin("0.10")
    @DecimalMax("10.00")
    private BigDecimal commissionPercentage = new BigDecimal("1.50");

    private Boolean active = true;

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getLoanName() {
        return loanName;
    }

    public void setLoanName(String loanName) {
        this.loanName = loanName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getMinAmount() {
        return minAmount;
    }

    public void setMinAmount(BigDecimal minAmount) {
        this.minAmount = minAmount;
    }

    public BigDecimal getMaxAmount() {
        return maxAmount;
    }

    public void setMaxAmount(BigDecimal maxAmount) {
        this.maxAmount = maxAmount;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public Integer getMinTenureMonths() {
        return minTenureMonths;
    }

    public void setMinTenureMonths(Integer minTenureMonths) {
        this.minTenureMonths = minTenureMonths;
    }

    public Integer getMaxTenureMonths() {
        return maxTenureMonths;
    }

    public void setMaxTenureMonths(Integer maxTenureMonths) {
        this.maxTenureMonths = maxTenureMonths;
    }

    public BigDecimal getProcessingFeePercent() {
        return processingFeePercent;
    }

    public void setProcessingFeePercent(BigDecimal processingFeePercent) {
        this.processingFeePercent = processingFeePercent;
    }

    public String getEligibilityCriteria() {
        return eligibilityCriteria;
    }

    public void setEligibilityCriteria(String eligibilityCriteria) {
        this.eligibilityCriteria = eligibilityCriteria;
    }

    public BigDecimal getCommissionPercentage() {
        return commissionPercentage;
    }

    public void setCommissionPercentage(BigDecimal commissionPercentage) {
        this.commissionPercentage = commissionPercentage;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
