package com.directagent.dsa.controller;

import com.directagent.dsa.dto.LoanProductRequest;
import com.directagent.dsa.dto.LoanProductResponse;
import com.directagent.dsa.service.LoanProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for bank loan product catalog management.
 */
@RestController
@RequestMapping("/api/loan-products")
public class LoanProductController {

    private final LoanProductService loanProductService;

    public LoanProductController(LoanProductService loanProductService) {
        this.loanProductService = loanProductService;
    }

    @GetMapping
    public ResponseEntity<List<LoanProductResponse>> listProducts(
            @RequestParam(defaultValue = "false") boolean activeOnly
    ) {
        return ResponseEntity.ok(loanProductService.getAllProducts(activeOnly));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoanProductResponse> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(loanProductService.getProductById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoanProductResponse> createProduct(@Valid @RequestBody LoanProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(loanProductService.createProduct(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoanProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody LoanProductRequest request
    ) {
        return ResponseEntity.ok(loanProductService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable Long id) {
        loanProductService.deleteProduct(id);
        return ResponseEntity.ok(Map.of("message", "Loan product deleted successfully"));
    }
}
