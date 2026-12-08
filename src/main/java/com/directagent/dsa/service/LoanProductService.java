package com.directagent.dsa.service;

import com.directagent.dsa.dto.LoanProductRequest;
import com.directagent.dsa.dto.LoanProductResponse;
import com.directagent.dsa.entity.LoanProduct;
import com.directagent.dsa.exception.BadRequestException;
import com.directagent.dsa.exception.DuplicateResourceException;
import com.directagent.dsa.exception.ResourceNotFoundException;
import com.directagent.dsa.repository.LoanProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Business service for loan product catalog operations.
 */
@Service
public class LoanProductService {

    private final LoanProductRepository loanProductRepository;

    public LoanProductService(LoanProductRepository loanProductRepository) {
        this.loanProductRepository = loanProductRepository;
    }

    @Transactional(readOnly = true)
    public List<LoanProductResponse> getAllProducts(boolean activeOnly) {
        List<LoanProduct> products = activeOnly
                ? loanProductRepository.findByActiveTrueOrderByIdAsc()
                : loanProductRepository.findAllByOrderByIdAsc();
        return products.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public LoanProductResponse getProductById(Long id) {
        return toResponse(findProductOrThrow(id));
    }

    @Transactional
    public LoanProductResponse createProduct(LoanProductRequest request) {
        validateRanges(request);
        String name = request.getLoanName().trim();
        if (loanProductRepository.existsByLoanNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Loan product '" + name + "' already exists");
        }

        LoanProduct product = new LoanProduct();
        String code = (request.getProductCode() != null && !request.getProductCode().isBlank())
                ? request.getProductCode().trim().toUpperCase()
                : generateUniqueProductCode();
        if (loanProductRepository.existsByProductCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Product code '" + code + "' already exists");
        }

        product.setProductCode(code);
        applyRequest(product, request);
        return toResponse(loanProductRepository.save(product));
    }

    @Transactional
    public LoanProductResponse updateProduct(Long id, LoanProductRequest request) {
        validateRanges(request);
        LoanProduct product = findProductOrThrow(id);
        String newName = request.getLoanName().trim();
        if (!product.getLoanName().equalsIgnoreCase(newName)
                && loanProductRepository.existsByLoanNameIgnoreCase(newName)) {
            throw new DuplicateResourceException("Loan product '" + newName + "' already exists");
        }

        applyRequest(product, request);
        return toResponse(loanProductRepository.save(product));
    }

    @Transactional
    public void deleteProduct(Long id) {
        LoanProduct product = findProductOrThrow(id);
        loanProductRepository.delete(product);
    }

    public LoanProduct findProductOrThrow(Long id) {
        return loanProductRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan product not found with ID: " + id));
    }

    private void validateRanges(LoanProductRequest request) {
        if (request.getMinAmount().compareTo(request.getMaxAmount()) > 0) {
            throw new BadRequestException("Minimum amount cannot exceed maximum amount");
        }
        if (request.getMinTenureMonths() > request.getMaxTenureMonths()) {
            throw new BadRequestException("Minimum tenure cannot exceed maximum tenure");
        }
    }

    private void applyRequest(LoanProduct product, LoanProductRequest request) {
        product.setLoanName(request.getLoanName().trim());
        product.setCategory(request.getCategory().trim());
        product.setDescription(request.getDescription().trim());
        product.setMinAmount(request.getMinAmount());
        product.setMaxAmount(request.getMaxAmount());
        product.setInterestRate(request.getInterestRate());
        product.setMinTenureMonths(request.getMinTenureMonths());
        product.setMaxTenureMonths(request.getMaxTenureMonths());
        product.setProcessingFeePercent(request.getProcessingFeePercent());
        product.setEligibilityCriteria(request.getEligibilityCriteria().trim());
        product.setCommissionPercentage(request.getCommissionPercentage() != null
                ? request.getCommissionPercentage()
                : new BigDecimal("1.50"));
        product.setActive(request.getActive() != null ? request.getActive() : true);
    }

    public LoanProductResponse toResponse(LoanProduct product) {
        LoanProductResponse dto = new LoanProductResponse();
        dto.setId(product.getId());
        dto.setProductCode(product.getProductCode());
        dto.setLoanName(product.getLoanName());
        dto.setCategory(product.getCategory());
        dto.setDescription(product.getDescription());
        dto.setMinAmount(product.getMinAmount());
        dto.setMaxAmount(product.getMaxAmount());
        dto.setInterestRate(product.getInterestRate());
        dto.setMinTenureMonths(product.getMinTenureMonths());
        dto.setMaxTenureMonths(product.getMaxTenureMonths());
        dto.setProcessingFeePercent(product.getProcessingFeePercent());
        dto.setEligibilityCriteria(product.getEligibilityCriteria());
        dto.setCommissionPercentage(product.getCommissionPercentage());
        dto.setActive(product.getActive());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        return dto;
    }

    private String generateUniqueProductCode() {
        long next = loanProductRepository.count() + 101;
        String candidate = "LP-" + next;
        while (loanProductRepository.existsByProductCodeIgnoreCase(candidate)) {
            candidate = "LP-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        }
        return candidate;
    }
}
