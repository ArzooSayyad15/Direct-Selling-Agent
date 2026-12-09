package com.directagent.dsa;

import com.directagent.dsa.entity.*;
import com.directagent.dsa.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DirectAgentDsaIntegrationTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private AdminRepository adminRepository;
    @Autowired private AgentRepository agentRepository;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private LoanProductRepository loanProductRepository;
    @Autowired private LoanApplicationRepository applicationRepository;
    @Autowired private DocumentRepository documentRepository;
    @Autowired private CommissionRepository commissionRepository;

    private String adminToken;

    @BeforeEach
    void setupTestData() throws Exception {
        commissionRepository.deleteAll();
        documentRepository.deleteAll();
        applicationRepository.deleteAll();
        customerRepository.deleteAll();
        agentRepository.deleteAll();
        loanProductRepository.deleteAll();
        adminRepository.deleteAll();

        Admin admin = new Admin();
        admin.setUsername("admin");
        admin.setFullName("Test Admin");
        admin.setEmail("admin@directagentdsa.demo");
        admin.setPassword(passwordEncoder.encode("UnitTestSecret#1"));
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        adminRepository.save(admin);

        LoanProduct product = new LoanProduct();
        product.setProductCode("LP-101");
        product.setLoanName("Personal Loan");
        product.setCategory("Unsecured");
        product.setDescription("Personal loan for testing");
        product.setMinAmount(new BigDecimal("50000"));
        product.setMaxAmount(new BigDecimal("2500000"));
        product.setInterestRate(new BigDecimal("11.25"));
        product.setMinTenureMonths(12);
        product.setMaxTenureMonths(60);
        product.setProcessingFeePercent(new BigDecimal("1.50"));
        product.setEligibilityCriteria("Age 21+");
        product.setCommissionPercentage(new BigDecimal("1.75"));
        product.setActive(true);
        loanProductRepository.save(product);

        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"admin\",\"password\":\"UnitTestSecret#1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn();

        adminToken = objectMapper.readTree(loginRes.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    void unauthorizedRequestsAreRejected() throws Exception {
        mockMvc.perform(get("/api/dashboard/admin"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void fullEndToEndLoanLifecycleAndCommissionFlow() throws Exception {
        // 1. Register an Agent
        MvcResult agentReg = mockMvc.perform(post("/api/auth/agent/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Rohan Agent",
                                  "email": "rohan.test@directagentdsa.demo",
                                  "password": "Password123",
                                  "phone": "9811100001",
                                  "city": "Pune",
                                  "state": "Maharashtra",
                                  "branchName": "Pune Central"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("AGENT"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn();

        JsonNode agentAuth = objectMapper.readTree(agentReg.getResponse().getContentAsString());
        String agentToken = agentAuth.get("token").asText();
        long agentId = agentAuth.get("userId").asLong();

        // 2. Agent cannot access Admin-only endpoints (403)
        mockMvc.perform(get("/api/dashboard/admin")
                        .header("Authorization", "Bearer " + agentToken))
                .andExpect(status().isForbidden());

        // 3. Agent creates a Customer
        MvcResult custRes = mockMvc.perform(post("/api/customers")
                        .header("Authorization", "Bearer " + agentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Aarav Test",
                                  "email": "aarav.test@directagentdsa.demo",
                                  "phone": "9822200001",
                                  "employmentType": "SALARIED",
                                  "employerName": "Demo Corp",
                                  "monthlyIncome": 85000,
                                  "city": "Pune"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.agentId").value(agentId))
                .andReturn();

        long customerId = objectMapper.readTree(custRes.getResponse().getContentAsString()).get("id").asLong();
        long productId = loanProductRepository.findAll().get(0).getId();

        // 4. Agent creates a Loan Application
        MvcResult appRes = mockMvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + agentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {
                                  "customerId": %d,
                                  "loanProductId": %d,
                                  "requestedAmount": 400000,
                                  "tenureMonths": 36,
                                  "purpose": "Home renovation"
                                }
                                """, customerId, productId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.estimatedEmi", greaterThan(0.0)))
                .andReturn();

        long appId = objectMapper.readTree(appRes.getResponse().getContentAsString()).get("id").asLong();

        // 5. Upload a demonstration document
        MockMultipartFile demoFile = new MockMultipartFile(
                "file", "demo_id.pdf", "application/pdf", "Dummy PDF content".getBytes());

        mockMvc.perform(multipart("/api/documents/upload")
                        .file(demoFile)
                        .param("applicationId", String.valueOf(appId))
                        .param("documentType", "IDENTITY_PROOF")
                        .header("Authorization", "Bearer " + agentToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fileName").value("demo_id.pdf"));

        // 6. Admin approves and disburses the application -> auto-calculates Commission (400000 * 1.50% = 6000)
        mockMvc.perform(patch("/api/applications/" + appId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\",\"remarks\":\"Verified\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // 7. Agent checks commission ledger
        MvcResult commList = mockMvc.perform(get("/api/commissions")
                        .header("Authorization", "Bearer " + agentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].commissionAmount").value(6000.00))
                .andExpect(jsonPath("$[0].status").value("PENDING"))
                .andReturn();

        long commId = objectMapper.readTree(commList.getResponse().getContentAsString()).get(0).get("id").asLong();

        // 8. Admin marks commission as PAID
        mockMvc.perform(put("/api/commissions/" + commId + "/pay")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"remarks\":\"Settled\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));

        // 9. Admin Dashboard reflects stats accurately
        mockMvc.perform(get("/api/dashboard/admin")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalApplications").value(1))
                .andExpect(jsonPath("$.approvedApplications").value(1))
                .andExpect(jsonPath("$.paidCommissionAmount").value(6000.00));
    }
}
