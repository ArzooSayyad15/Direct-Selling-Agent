package com.directagent.dsa.repository;

import com.directagent.dsa.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    @Query("SELECT d FROM Document d JOIN FETCH d.loanApplication la WHERE la.id = :applicationId ORDER BY d.uploadedAt DESC")
    List<Document> findByLoanApplicationIdOrderByUploadedAtDesc(@Param("applicationId") Long applicationId);

    @Query("SELECT d FROM Document d JOIN FETCH d.loanApplication la JOIN FETCH la.customer c LEFT JOIN FETCH la.agent a ORDER BY d.uploadedAt DESC")
    List<Document> findAllWithApplicationDetails();

    @Query("SELECT d FROM Document d JOIN FETCH d.loanApplication la JOIN FETCH la.customer c LEFT JOIN FETCH la.agent a WHERE a.id = :agentId ORDER BY d.uploadedAt DESC")
    List<Document> findByAgentId(@Param("agentId") Long agentId);

    @Query("SELECT d FROM Document d JOIN FETCH d.loanApplication la JOIN FETCH la.customer c WHERE c.id = :customerId ORDER BY d.uploadedAt DESC")
    List<Document> findByCustomerId(@Param("customerId") Long customerId);
}
