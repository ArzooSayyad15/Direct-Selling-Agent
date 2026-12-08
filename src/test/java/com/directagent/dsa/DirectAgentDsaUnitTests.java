package com.directagent.dsa;

import com.directagent.dsa.entity.*;
import com.directagent.dsa.repository.AgentRepository;
import com.directagent.dsa.repository.CommissionRepository;
import com.directagent.dsa.repository.CustomerRepository;
import com.directagent.dsa.repository.LoanApplicationRepository;
import com.directagent.dsa.repository.LoanProductRepository;
import com.directagent.dsa.security.JwtUtil;
import com.directagent.dsa.security.UserPrincipal;
import com.directagent.dsa.service.CommissionService;
import com.directagent.dsa.service.LoanApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Fast, standalone JUnit 5 unit tests for JWT, BCrypt, EMI math, and Commission calculation.
 */
class DirectAgentDsaUnitTests {

    @Test
    void jwtGenerateValidateAndRejectTampering() {
        JwtUtil jwtUtil = new JwtUtil("DirectAgentDSA2026TestSecretKeyForHMACSHA256SigningVerification", 3600000L);
        UserPrincipal principal = new UserPrincipal(
                1L, "admin", "Vikramaditya Rao", "admin@directagentdsa.demo", "hashed", Role.ADMIN, true);

        String token = jwtUtil.generateToken(principal);
        assertNotNull(token);

        Map<String, Object> claims = jwtUtil.parseAndValidate(token);
        assertNotNull(claims);
        assertEquals("admin", jwtUtil.extractUsername(claims));
        assertEquals(Role.ADMIN, jwtUtil.extractRole(claims));

        String tampered = token.substring(0, token.length() - 2) + "xx";
        assertNull(jwtUtil.parseAndValidate(tampered));
    }

    @Test
    void bcryptHashesMatchSqlSeedPasswords() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        assertTrue(encoder.matches("Admin@123", "$2a$10$eAn3tbX9ECcJjc6uOrVS0OXJFuCAGoC//otLw5yvpuFqKCNgLtl6q"));
        assertTrue(encoder.matches("Agent@123", "$2a$10$gNmd0UrcMd0nc0m3hFCBn.iLpYQ0uuZMJvztyeR9XU0q3gWHDmkx2"));
        assertTrue(encoder.matches("Customer@123", "$2a$10$64Rjv2ZI25w9GuLs4M.RYu5z5LlAIu2hE3ck1RxuE5kMW54pwEn26"));
        assertFalse(encoder.matches("WrongPassword", "$2a$10$eAn3tbX9ECcJjc6uOrVS0OXJFuCAGoC//otLw5yvpuFqKCNgLtl6q"));
    }

    @Test
    void monthlyEmiCalculationIsAccurate() {
        LoanApplicationService service = new LoanApplicationService(null, null, null, null, null);
        BigDecimal emi = service.calculateMonthlyEmi(new BigDecimal("400000"), new BigDecimal("11.25"), 36);
        assertEquals(new BigDecimal("13142.89"), emi);
    }

    @Test
    void commissionCalculationComputesCorrectPercentageAndAmount() {
        CommissionRepository commRepo = (CommissionRepository) Proxy.newProxyInstance(
                CommissionRepository.class.getClassLoader(),
                new Class<?>[]{CommissionRepository.class},
                (proxy, method, args) -> {
                    if ("findByLoanApplicationId".equals(method.getName())) {
                        return Optional.empty();
                    }
                    if ("save".equals(method.getName())) {
                        return args[0];
                    }
                    return null;
                }
        );

        CommissionService commissionService = new CommissionService(
                commRepo,
                (LoanApplicationRepository) null,
                (AgentRepository) null
        );

        Agent agent = new Agent();
        agent.setId(1L);
        agent.setAgentCode("DSA-1001");
        agent.setFullName("Rohan Kulkarni");
        agent.setCommissionRate(new BigDecimal("1.75"));

        LoanProduct product = new LoanProduct();
        product.setLoanName("Personal Loan");
        product.setCommissionPercentage(new BigDecimal("1.50"));

        LoanApplication app = new LoanApplication();
        app.setId(10L);
        app.setApplicationNumber("APP-2026-0010");
        app.setAgent(agent);
        app.setLoanProduct(product);
        app.setRequestedAmount(new BigDecimal("400000.00"));
        app.setStatus(ApplicationStatus.APPROVED);

        Commission commission = commissionService.ensureCommissionForApplication(app);
        assertEquals(new BigDecimal("1.75"), commission.getCommissionPercentage());
        assertEquals(new BigDecimal("7000.00"), commission.getCommissionAmount());
        assertEquals(CommissionStatus.PENDING, commission.getStatus());
    }
}
