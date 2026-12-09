package com.directagent.dsa.config;

import com.directagent.dsa.entity.*;
import com.directagent.dsa.repository.*;
import com.directagent.dsa.service.LoanApplicationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Seeds fictional demonstration records if the database is empty on startup.
 */
@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final AgentRepository agentRepository;
    private final CustomerRepository customerRepository;
    private final LoanProductRepository loanProductRepository;
    private final LoanApplicationRepository applicationRepository;
    private final DocumentRepository documentRepository;
    private final CommissionRepository commissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final LoanApplicationService loanApplicationService;
    private final String seedAdminPassword;
    private final String seedAgentPassword;
    private final String seedCustomerPassword;

    public DataInitializer(
            AdminRepository adminRepository,
            AgentRepository agentRepository,
            CustomerRepository customerRepository,
            LoanProductRepository loanProductRepository,
            LoanApplicationRepository applicationRepository,
            DocumentRepository documentRepository,
            CommissionRepository commissionRepository,
            PasswordEncoder passwordEncoder,
            LoanApplicationService loanApplicationService,
            @Value("${app.seed.admin-password:}") String seedAdminPassword,
            @Value("${app.seed.agent-password:}") String seedAgentPassword,
            @Value("${app.seed.customer-password:}") String seedCustomerPassword
    ) {
        this.adminRepository = adminRepository;
        this.agentRepository = agentRepository;
        this.customerRepository = customerRepository;
        this.loanProductRepository = loanProductRepository;
        this.applicationRepository = applicationRepository;
        this.documentRepository = documentRepository;
        this.commissionRepository = commissionRepository;
        this.passwordEncoder = passwordEncoder;
        this.loanApplicationService = loanApplicationService;
        this.seedAdminPassword = seedAdminPassword;
        this.seedAgentPassword = seedAgentPassword;
        this.seedCustomerPassword = seedCustomerPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (adminRepository.count() > 0 || loanProductRepository.count() > 0) {
            return;
        }

        // 1. Admins
        Admin admin1 = new Admin();
        admin1.setUsername("admin");
        admin1.setFullName("Vikramaditya Rao");
        admin1.setEmail("admin@directagentdsa.demo");
        String adminRawPwd = resolveSeedPassword(seedAdminPassword);
        admin1.setPassword(passwordEncoder.encode(adminRawPwd));
        admin1.setPhone("9800000101");
        admin1.setRole(Role.ADMIN);
        admin1.setActive(true);

        Admin admin2 = new Admin();
        admin2.setUsername("manager");
        admin2.setFullName("Ananya Deshmukh");
        admin2.setEmail("manager@directagentdsa.demo");
        admin2.setPassword(passwordEncoder.encode(adminRawPwd));
        admin2.setPhone("9800000102");
        admin2.setRole(Role.ADMIN);
        admin2.setActive(true);
        adminRepository.saveAll(List.of(admin1, admin2));

        // 2. Agents
        Agent agent1 = createAgent("DSA-1001", "Rohan Kulkarni", "rohan.agent@directagentdsa.demo", "9811100001", "Pune", "Maharashtra", "Pune Central Branch", "1.75");
        Agent agent2 = createAgent("DSA-1002", "Meera Nair", "meera.agent@directagentdsa.demo", "9811100002", "Bengaluru", "Karnataka", "Indiranagar Hub", "1.50");
        Agent agent3 = createAgent("DSA-1003", "Siddharth Verma", "siddharth.agent@directagentdsa.demo", "9811100003", "Mumbai", "Maharashtra", "Andheri West Branch", "1.60");
        agentRepository.saveAll(List.of(agent1, agent2, agent3));

        // 3. Customers
        Customer c1 = createCustomer("CUST-1001", "Aarav Sharma", "aarav.customer@directagentdsa.demo", "9822200001", LocalDate.of(1992, 5, 14), "12 MG Road", "Pune", "Maharashtra", "411001", "DEMO-ID-1001", EmploymentType.SALARIED, "BlueSky Tech Pvt Ltd", "85000", agent1);
        Customer c2 = createCustomer("CUST-1002", "Priya Iyer", "priya.customer@directagentdsa.demo", "9822200002", LocalDate.of(1989, 11, 20), "44 Residency Road", "Bengaluru", "Karnataka", "560025", "DEMO-ID-1002", EmploymentType.SALARIED, "CloudWave Systems", "125000", agent2);
        Customer c3 = createCustomer("CUST-1003", "Kabir Mehta", "kabir.customer@directagentdsa.demo", "9822200003", LocalDate.of(1985, 3, 8), "88 Link Road", "Mumbai", "Maharashtra", "400053", "DEMO-ID-1003", EmploymentType.BUSINESS, "Mehta Logistics LLP", "210000", agent3);
        Customer c4 = createCustomer("CUST-1004", "Neha Joshi", "neha.customer@directagentdsa.demo", "9822200004", LocalDate.of(2001, 8, 22), "21 FC Road", "Pune", "Maharashtra", "411004", "DEMO-ID-1004", EmploymentType.STUDENT, "Apex Engineering Institute", "25000", agent1);
        Customer c5 = createCustomer("CUST-1005", "Devansh Patel", "devansh.customer@directagentdsa.demo", "9822200005", LocalDate.of(1990, 1, 30), "15 SG Highway", "Ahmedabad", "Gujarat", "380015", "DEMO-ID-1005", EmploymentType.SELF_EMPLOYED, "Patel Design Studio", "95000", agent2);
        customerRepository.saveAll(List.of(c1, c2, c3, c4, c5));

        // 4. Loan Products
        LoanProduct p1 = createProduct("LP-101", "Personal Loan", "Unsecured", "Flexible unsecured loan for medical, travel, wedding, or personal needs with quick approval.", "50000", "2500000", "11.25", 12, 60, "1.50", "Age 21-58 years, minimum monthly income Rs. 25,000, stable employment.", "1.75");
        LoanProduct p2 = createProduct("LP-102", "Home Loan", "Secured", "Long-tenure housing finance for purchasing, constructing, or renovating residential property.", "500000", "50000000", "8.65", 60, 360, "0.50", "Age 23-65 years, minimum monthly income Rs. 40,000, clear property title.", "1.25");
        LoanProduct p3 = createProduct("LP-103", "Car Loan", "Auto", "Up to 90% on-road financing for new and pre-owned passenger vehicles.", "100000", "10000000", "9.40", 12, 84, "1.00", "Age 21-60 years, minimum monthly income Rs. 30,000, valid driving license.", "1.50");
        LoanProduct p4 = createProduct("LP-104", "Education Loan", "Education", "Comprehensive academic financing covering tuition, hostel, and study expenses in India or abroad.", "100000", "7500000", "9.85", 24, 180, "0.75", "Confirmed admission in recognized university/college with co-applicant income.", "1.40");
        LoanProduct p5 = createProduct("LP-105", "Business Loan", "Commercial", "Working capital and expansion term loan for MSMEs, traders, and self-employed professionals.", "200000", "20000000", "12.50", 12, 84, "2.00", "Minimum 2 years business vintage, annual turnover Rs. 15 Lakhs+.", "2.00");
        loanProductRepository.saveAll(List.of(p1, p2, p3, p4, p5));

        // 5. Loan Applications (8 sample applications across all statuses)
        LoanApplication a1 = createApp("APP-2026-0001", c1, agent1, p1, "400000", 36, "Home interior renovation", ApplicationStatus.DISBURSED, "All KYC verified and funds disbursed.", LocalDate.now().minusDays(25), LocalDate.now().minusDays(20), LocalDate.now().minusDays(18));
        LoanApplication a2 = createApp("APP-2026-0002", c2, agent2, p2, "4500000", 240, "Purchase of 3BHK apartment", ApplicationStatus.APPROVED, "Sanction letter issued; disbursement scheduled.", LocalDate.now().minusDays(15), LocalDate.now().minusDays(5), null);
        LoanApplication a3 = createApp("APP-2026-0003", c3, agent3, p5, "1800000", 48, "Fleet expansion working capital", ApplicationStatus.DISBURSED, "Disbursed to business account.", LocalDate.now().minusDays(30), LocalDate.now().minusDays(24), LocalDate.now().minusDays(20));
        LoanApplication a4 = createApp("APP-2026-0004", c4, agent1, p4, "1200000", 84, "M.Tech university tuition fees", ApplicationStatus.UNDER_REVIEW, "Co-applicant income assessment in progress.", LocalDate.now().minusDays(7), LocalDate.now().minusDays(2), null);
        LoanApplication a5 = createApp("APP-2026-0005", c5, agent2, p3, "950000", 60, "Electric SUV purchase", ApplicationStatus.DOCUMENT_PENDING, "Awaiting updated bank statement.", LocalDate.now().minusDays(6), LocalDate.now().minusDays(1), null);
        LoanApplication a6 = createApp("APP-2026-0006", c1, agent1, p3, "700000", 48, "Compact sedan purchase", ApplicationStatus.SUBMITTED, "Initial application submitted by agent.", LocalDate.now().minusDays(2), null, null);
        LoanApplication a7 = createApp("APP-2026-0007", c3, agent3, p1, "300000", 24, "Short term liquidity", ApplicationStatus.REJECTED, "Debt-to-income ratio exceeded policy limit.", LocalDate.now().minusDays(18), LocalDate.now().minusDays(12), null);
        LoanApplication a8 = createApp("APP-2026-0008", c2, agent2, p1, "250000", 24, "Family vacation loan", ApplicationStatus.CANCELLED, "Customer opted out before verification.", LocalDate.now().minusDays(10), null, null);
        applicationRepository.saveAll(List.of(a1, a2, a3, a4, a5, a6, a7, a8));

        // 6. Sample Document Metadata
        Document d1 = createDoc(a1, DocumentType.IDENTITY_PROOF, "demo_id_aarav.pdf", DocumentVerificationStatus.VERIFIED, agent1.getEmail());
        Document d2 = createDoc(a1, DocumentType.INCOME_PROOF, "demo_salary_aarav.pdf", DocumentVerificationStatus.VERIFIED, agent1.getEmail());
        Document d3 = createDoc(a2, DocumentType.PROPERTY_DOCS, "demo_property_agreement_priya.pdf", DocumentVerificationStatus.VERIFIED, agent2.getEmail());
        Document d4 = createDoc(a4, DocumentType.EDUCATION_DOCS, "demo_admission_letter_neha.pdf", DocumentVerificationStatus.UPLOADED, c4.getEmail());
        documentRepository.saveAll(List.of(d1, d2, d3, d4));

        // 7. Sample Commissions for Approved / Disbursed applications
        Commission com1 = createCommission(a1, agent1, "7000.00", CommissionStatus.PAID, "Settled in monthly DSA payout cycle", LocalDateTime.now().minusDays(10));
        Commission com2 = createCommission(a2, agent2, "67500.00", CommissionStatus.PENDING, "Pending disbursement confirmation", null);
        Commission com3 = createCommission(a3, agent3, "28800.00", CommissionStatus.PAID, "Settled via NEFT demonstration batch", LocalDateTime.now().minusDays(8));
        commissionRepository.saveAll(List.of(com1, com2, com3));
    }

    private Agent createAgent(String code, String name, String email, String phone, String city, String state, String branch, String rate) {
        Agent a = new Agent();
        a.setAgentCode(code);
        a.setFullName(name);
        a.setEmail(email);
        a.setPassword(passwordEncoder.encode(resolveSeedPassword(seedAgentPassword)));
        a.setPhone(phone);
        a.setCity(city);
        a.setState(state);
        a.setBranchName(branch);
        a.setCommissionRate(new BigDecimal(rate));
        a.setStatus(AgentStatus.ACTIVE);
        a.setRole(Role.AGENT);
        return a;
    }

    private Customer createCustomer(String code, String name, String email, String phone, LocalDate dob, String addr, String city, String state, String pin, String idRef, EmploymentType empType, String employer, String income, Agent agent) {
        Customer c = new Customer();
        c.setCustomerCode(code);
        c.setFullName(name);
        c.setEmail(email);
        c.setPassword(passwordEncoder.encode(resolveSeedPassword(seedCustomerPassword)));
        c.setPhone(phone);
        c.setDateOfBirth(dob);
        c.setAddress(addr);
        c.setCity(city);
        c.setState(state);
        c.setPincode(pin);
        c.setIdDocumentRef(idRef);
        c.setEmploymentType(empType);
        c.setEmployerName(employer);
        c.setMonthlyIncome(new BigDecimal(income));
        c.setAgent(agent);
        c.setRole(Role.CUSTOMER);
        return c;
    }

    private LoanProduct createProduct(String code, String name, String category, String desc, String minAmt, String maxAmt, String rate, int minTen, int maxTen, String fee, String elig, String commPct) {
        LoanProduct p = new LoanProduct();
        p.setProductCode(code);
        p.setLoanName(name);
        p.setCategory(category);
        p.setDescription(desc);
        p.setMinAmount(new BigDecimal(minAmt));
        p.setMaxAmount(new BigDecimal(maxAmt));
        p.setInterestRate(new BigDecimal(rate));
        p.setMinTenureMonths(minTen);
        p.setMaxTenureMonths(maxTen);
        p.setProcessingFeePercent(new BigDecimal(fee));
        p.setEligibilityCriteria(elig);
        p.setCommissionPercentage(new BigDecimal(commPct));
        p.setActive(true);
        return p;
    }

    private LoanApplication createApp(String appNo, Customer c, Agent a, LoanProduct p, String amt, int tenure, String purpose, ApplicationStatus status, String remarks, LocalDate applied, LocalDate reviewed, LocalDate disbursed) {
        LoanApplication app = new LoanApplication();
        app.setApplicationNumber(appNo);
        app.setCustomer(c);
        app.setAgent(a);
        app.setLoanProduct(p);
        app.setRequestedAmount(new BigDecimal(amt));
        app.setTenureMonths(tenure);
        app.setInterestRate(p.getInterestRate());
        app.setEstimatedEmi(loanApplicationService.calculateMonthlyEmi(new BigDecimal(amt), p.getInterestRate(), tenure));
        app.setPurpose(purpose);
        app.setStatus(status);
        app.setRemarks(remarks);
        app.setAppliedDate(applied);
        app.setReviewedDate(reviewed);
        app.setDisbursedDate(disbursed);
        return app;
    }

    private Document createDoc(LoanApplication app, DocumentType type, String fileName, DocumentVerificationStatus status, String uploadedBy) {
        Document d = new Document();
        d.setLoanApplication(app);
        d.setDocumentType(type);
        d.setFileName(fileName);
        d.setStoredFileName("demo_" + fileName);
        d.setContentType("application/pdf");
        d.setFileSize(245760L);
        d.setFilePath("./uploads/demo_" + fileName);
        d.setVerificationStatus(status);
        d.setUploadedBy(uploadedBy);
        return d;
    }

    private Commission createCommission(LoanApplication app, Agent agent, String amount, CommissionStatus status, String remarks, LocalDateTime paidAt) {
        Commission c = new Commission();
        c.setLoanApplication(app);
        c.setAgent(agent);
        c.setLoanAmount(app.getRequestedAmount());
        c.setCommissionPercentage(agent.getCommissionRate());
        c.setCommissionAmount(new BigDecimal(amount));
        c.setStatus(status);
        c.setRemarks(remarks);
        c.setCalculatedAt(LocalDateTime.now().minusDays(12));
        c.setPaidAt(paidAt);
        return c;
    }

    private String resolveSeedPassword(String configuredPassword) {
        return (configuredPassword != null && !configuredPassword.isBlank())
                ? configuredPassword
                : UUID.randomUUID().toString();
    }
}
