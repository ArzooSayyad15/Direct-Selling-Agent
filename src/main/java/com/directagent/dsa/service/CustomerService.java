package com.directagent.dsa.service;

import com.directagent.dsa.dto.CustomerRequest;
import com.directagent.dsa.dto.CustomerResponse;
import com.directagent.dsa.entity.Agent;
import com.directagent.dsa.entity.Customer;
import com.directagent.dsa.entity.EmploymentType;
import com.directagent.dsa.entity.Role;
import com.directagent.dsa.exception.BadRequestException;
import com.directagent.dsa.exception.DuplicateResourceException;
import com.directagent.dsa.exception.ResourceNotFoundException;
import com.directagent.dsa.repository.AgentRepository;
import com.directagent.dsa.repository.CustomerRepository;
import com.directagent.dsa.security.UserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Business service for managing customer profiles and agent-customer associations.
 */
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AgentRepository agentRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(
            CustomerRepository customerRepository,
            AgentRepository agentRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.customerRepository = customerRepository;
        this.agentRepository = agentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CustomerResponse registerCustomer(CustomerRequest request) {
        if (request.getPassword() == null || request.getPassword().trim().length() < 6) {
            throw new BadRequestException("Password of at least 6 characters is required for registration");
        }
        return saveNewCustomer(request, null);
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request, UserPrincipal currentUser) {
        if (currentUser.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Customers cannot create other customer records");
        }
        return saveNewCustomer(request, currentUser);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers(String keyword, Long agentId, UserPrincipal currentUser) {
        if (currentUser.getRole() == Role.CUSTOMER) {
            Customer self = findCustomerOrThrow(currentUser.getId());
            return List.of(toResponse(self));
        }
        Long effectiveAgentId = currentUser.getRole() == Role.AGENT ? currentUser.getId() : agentId;
        return customerRepository.searchCustomers(keyword, effectiveAgentId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id, UserPrincipal currentUser) {
        Customer customer = findCustomerOrThrow(id);
        enforceCustomerReadWriteAccess(customer, currentUser);
        return toResponse(customer);
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request, UserPrincipal currentUser) {
        Customer customer = findCustomerOrThrow(id);
        enforceCustomerReadWriteAccess(customer, currentUser);

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (!customer.getEmail().equalsIgnoreCase(normalizedEmail)
                && customerRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Another customer already uses email " + normalizedEmail);
        }

        customer.setFullName(request.getFullName().trim());
        customer.setEmail(normalizedEmail);
        customer.setPhone(request.getPhone().trim());
        customer.setDateOfBirth(request.getDateOfBirth());
        customer.setAddress(trimOrNull(request.getAddress()));
        customer.setCity(trimOrNull(request.getCity()));
        customer.setState(trimOrNull(request.getState()));
        customer.setPincode(trimOrNull(request.getPincode()));
        customer.setIdDocumentRef(trimOrNull(request.getIdDocumentRef()));
        customer.setEmploymentType(request.getEmploymentType() != null
                ? request.getEmploymentType()
                : EmploymentType.SALARIED);
        customer.setEmployerName(trimOrNull(request.getEmployerName()));
        customer.setMonthlyIncome(request.getMonthlyIncome() != null
                ? request.getMonthlyIncome()
                : BigDecimal.ZERO);

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            customer.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        if (currentUser.getRole() == Role.ADMIN && request.getAgentId() != null) {
            Agent agent = agentRepository.findById(request.getAgentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agent not found with ID: " + request.getAgentId()));
            customer.setAgent(agent);
        }

        return toResponse(customerRepository.save(customer));
    }

    @Transactional
    public void deleteCustomer(Long id, UserPrincipal currentUser) {
        Customer customer = findCustomerOrThrow(id);
        if (currentUser.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Customers cannot delete accounts");
        }
        if (currentUser.getRole() == Role.AGENT && (customer.getAgent() == null || !customer.getAgent().getId().equals(currentUser.getId()))) {
            throw new AccessDeniedException("Agents can only delete customers assigned to them");
        }
        customerRepository.delete(customer);
    }

    public Customer findCustomerOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
    }

    private CustomerResponse saveNewCustomer(CustomerRequest request, UserPrincipal currentUser) {
        String email = request.getEmail().trim().toLowerCase();
        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("A customer with email " + email + " already exists");
        }

        Customer customer = new Customer();
        customer.setCustomerCode(generateUniqueCustomerCode());
        customer.setFullName(request.getFullName().trim());
        customer.setEmail(email);
        String rawPassword = (request.getPassword() != null && !request.getPassword().isBlank())
                ? request.getPassword()
                : UUID.randomUUID().toString();
        customer.setPassword(passwordEncoder.encode(rawPassword));
        customer.setPhone(request.getPhone().trim());
        customer.setDateOfBirth(request.getDateOfBirth());
        customer.setAddress(trimOrNull(request.getAddress()));
        customer.setCity(trimOrNull(request.getCity()));
        customer.setState(trimOrNull(request.getState()));
        customer.setPincode(trimOrNull(request.getPincode()));
        customer.setIdDocumentRef(trimOrNull(request.getIdDocumentRef()));
        customer.setEmploymentType(request.getEmploymentType() != null
                ? request.getEmploymentType()
                : EmploymentType.SALARIED);
        customer.setEmployerName(trimOrNull(request.getEmployerName()));
        customer.setMonthlyIncome(request.getMonthlyIncome() != null
                ? request.getMonthlyIncome()
                : BigDecimal.ZERO);
        customer.setRole(Role.CUSTOMER);

        if (currentUser != null && currentUser.getRole() == Role.AGENT) {
            Agent agent = agentRepository.findById(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Logged-in agent not found"));
            customer.setAgent(agent);
        } else if (request.getAgentId() != null) {
            Agent agent = agentRepository.findById(request.getAgentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agent not found with ID: " + request.getAgentId()));
            customer.setAgent(agent);
        }

        return toResponse(customerRepository.save(customer));
    }

    private void enforceCustomerReadWriteAccess(Customer customer, UserPrincipal currentUser) {
        if (currentUser.getRole() == Role.CUSTOMER && !customer.getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Customers can only access their own profile");
        }
        if (currentUser.getRole() == Role.AGENT
                && customer.getAgent() != null
                && !customer.getAgent().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Agents can only access their assigned or unassigned customers");
        }
    }

    public CustomerResponse toResponse(Customer customer) {
        CustomerResponse dto = new CustomerResponse();
        dto.setId(customer.getId());
        dto.setCustomerCode(customer.getCustomerCode());
        dto.setFullName(customer.getFullName());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        dto.setDateOfBirth(customer.getDateOfBirth());
        dto.setAddress(customer.getAddress());
        dto.setCity(customer.getCity());
        dto.setState(customer.getState());
        dto.setPincode(customer.getPincode());
        dto.setIdDocumentRef(customer.getIdDocumentRef());
        dto.setEmploymentType(customer.getEmploymentType());
        dto.setEmployerName(customer.getEmployerName());
        dto.setMonthlyIncome(customer.getMonthlyIncome());
        if (customer.getAgent() != null) {
            dto.setAgentId(customer.getAgent().getId());
            dto.setAgentCode(customer.getAgent().getAgentCode());
            dto.setAgentName(customer.getAgent().getFullName());
        }
        dto.setRole(customer.getRole());
        dto.setCreatedAt(customer.getCreatedAt());
        dto.setUpdatedAt(customer.getUpdatedAt());
        return dto;
    }

    private String generateUniqueCustomerCode() {
        long next = customerRepository.count() + 1001;
        String candidate = "CUST-" + next;
        while (customerRepository.existsByCustomerCodeIgnoreCase(candidate)) {
            candidate = "CUST-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        }
        return candidate;
    }

    private String trimOrNull(String val) {
        return val != null && !val.trim().isEmpty() ? val.trim() : null;
    }
}
