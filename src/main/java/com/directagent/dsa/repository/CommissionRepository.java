package com.directagent.dsa.repository;

import com.directagent.dsa.entity.Commission;
import com.directagent.dsa.entity.CommissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CommissionRepository extends JpaRepository<Commission, Long> {
    Optional<Commission> findByLoanApplicationId(Long loanApplicationId);

    @Query("SELECT c FROM Commission c JOIN FETCH c.loanApplication la JOIN FETCH la.customer JOIN FETCH la.loanProduct JOIN FETCH c.agent a ORDER BY c.calculatedAt DESC")
    List<Commission> findAllWithDetails();

    @Query("SELECT c FROM Commission c JOIN FETCH c.loanApplication la JOIN FETCH la.customer JOIN FETCH la.loanProduct JOIN FETCH c.agent a WHERE a.id = :agentId ORDER BY c.calculatedAt DESC")
    List<Commission> findByAgentIdWithDetails(@Param("agentId") Long agentId);

    @Query("SELECT COALESCE(SUM(c.commissionAmount), 0) FROM Commission c WHERE c.status = :status")
    BigDecimal sumCommissionAmountByStatus(@Param("status") CommissionStatus status);

    @Query("SELECT COALESCE(SUM(c.commissionAmount), 0) FROM Commission c WHERE c.agent.id = :agentId AND c.status = :status")
    BigDecimal sumCommissionAmountByAgentAndStatus(@Param("agentId") Long agentId, @Param("status") CommissionStatus status);

    @Query("SELECT COALESCE(SUM(c.commissionAmount), 0) FROM Commission c WHERE c.agent.id = :agentId")
    BigDecimal sumCommissionAmountByAgent(@Param("agentId") Long agentId);
}
