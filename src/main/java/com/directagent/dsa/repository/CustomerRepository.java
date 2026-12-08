package com.directagent.dsa.repository;

import com.directagent.dsa.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmailIgnoreCase(String email);
    Optional<Customer> findByCustomerCodeIgnoreCase(String customerCode);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByCustomerCodeIgnoreCase(String customerCode);
    List<Customer> findByAgentIdOrderByCreatedAtDesc(Long agentId);
    long countByAgentId(Long agentId);

    @Query("SELECT c FROM Customer c LEFT JOIN FETCH c.agent WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.phone) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.customerCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.city) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:agentId IS NULL OR c.agent.id = :agentId) " +
           "ORDER BY c.createdAt DESC")
    List<Customer> searchCustomers(@Param("keyword") String keyword, @Param("agentId") Long agentId);
}
