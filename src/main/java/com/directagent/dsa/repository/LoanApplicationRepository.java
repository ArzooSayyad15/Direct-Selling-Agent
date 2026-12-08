package com.directagent.dsa.repository;

import com.directagent.dsa.entity.ApplicationStatus;
import com.directagent.dsa.entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {

    Optional<LoanApplication> findByApplicationNumberIgnoreCase(String applicationNumber);

    List<LoanApplication> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<LoanApplication> findByAgentIdOrderByCreatedAtDesc(Long agentId);

    long countByStatus(ApplicationStatus status);

    long countByAgentId(Long agentId);

    long countByAgentIdAndStatus(Long agentId, ApplicationStatus status);

    @Query("SELECT COALESCE(SUM(l.requestedAmount), 0) FROM LoanApplication l WHERE l.status = :status")
    BigDecimal sumRequestedAmountByStatus(@Param("status") ApplicationStatus status);

    @Query("SELECT COALESCE(SUM(l.requestedAmount), 0) FROM LoanApplication l WHERE l.agent.id = :agentId AND l.status = :status")
    BigDecimal sumRequestedAmountByAgentAndStatus(@Param("agentId") Long agentId, @Param("status") ApplicationStatus status);

    @Query("SELECT l FROM LoanApplication l " +
           "JOIN FETCH l.customer c " +
           "LEFT JOIN FETCH l.agent a " +
           "JOIN FETCH l.loanProduct p " +
           "WHERE (:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(l.applicationNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.loanName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:status IS NULL OR l.status = :status) " +
           "AND (:agentId IS NULL OR a.id = :agentId) " +
           "AND (:productId IS NULL OR p.id = :productId) " +
           "AND (:customerId IS NULL OR c.id = :customerId) " +
           "ORDER BY l.createdAt DESC")
    List<LoanApplication> searchApplications(
            @Param("keyword") String keyword,
            @Param("status") ApplicationStatus status,
            @Param("agentId") Long agentId,
            @Param("productId") Long productId,
            @Param("customerId") Long customerId
    );
}
