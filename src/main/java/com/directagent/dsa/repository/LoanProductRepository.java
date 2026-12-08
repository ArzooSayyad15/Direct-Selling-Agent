package com.directagent.dsa.repository;

import com.directagent.dsa.entity.LoanProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoanProductRepository extends JpaRepository<LoanProduct, Long> {
    Optional<LoanProduct> findByProductCodeIgnoreCase(String productCode);
    boolean existsByLoanNameIgnoreCase(String loanName);
    boolean existsByProductCodeIgnoreCase(String productCode);
    List<LoanProduct> findByActiveTrueOrderByIdAsc();
    List<LoanProduct> findAllByOrderByIdAsc();
}
