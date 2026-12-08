package com.directagent.dsa.repository;

import com.directagent.dsa.entity.Agent;
import com.directagent.dsa.entity.AgentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AgentRepository extends JpaRepository<Agent, Long> {
    Optional<Agent> findByEmailIgnoreCase(String email);
    Optional<Agent> findByAgentCodeIgnoreCase(String agentCode);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByAgentCodeIgnoreCase(String agentCode);
    long countByStatus(AgentStatus status);

    @Query("SELECT a FROM Agent a WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(a.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.agentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.city) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:status IS NULL OR a.status = :status) " +
           "ORDER BY a.createdAt DESC")
    List<Agent> searchAgents(@Param("keyword") String keyword, @Param("status") AgentStatus status);
}
