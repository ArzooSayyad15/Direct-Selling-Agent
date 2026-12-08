package com.directagent.dsa.service;

import com.directagent.dsa.dto.AgentRegisterRequest;
import com.directagent.dsa.dto.AgentResponse;
import com.directagent.dsa.dto.AuthResponse;
import com.directagent.dsa.dto.CustomerRequest;
import com.directagent.dsa.dto.CustomerResponse;
import com.directagent.dsa.dto.LoginRequest;
import com.directagent.dsa.entity.Role;
import com.directagent.dsa.repository.AdminRepository;
import com.directagent.dsa.repository.AgentRepository;
import com.directagent.dsa.repository.CustomerRepository;
import com.directagent.dsa.security.CustomUserDetailsService;
import com.directagent.dsa.security.JwtUtil;
import com.directagent.dsa.security.UserPrincipal;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Handles login and self-registration authentication flows for Admin, Agent, and Customer users.
 */
@Service
public class AuthService {

    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AgentService agentService;
    private final CustomerService customerService;
    private final AdminRepository adminRepository;
    private final AgentRepository agentRepository;
    private final CustomerRepository customerRepository;

    public AuthService(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            AgentService agentService,
            CustomerService customerService,
            AdminRepository adminRepository,
            AgentRepository agentRepository,
            CustomerRepository customerRepository
    ) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.agentService = agentService;
        this.customerService = customerService;
        this.adminRepository = adminRepository;
        this.agentRepository = agentRepository;
        this.customerRepository = customerRepository;
    }

    public AuthResponse login(LoginRequest request) {
        UserPrincipal principal;
        try {
            principal = userDetailsService.loadUserByIdentifierAndRole(
                    request.getIdentifier().trim(),
                    request.getRole()
            );
        } catch (Exception ex) {
            throw new BadCredentialsException("Invalid username/email or password");
        }

        if (!principal.isEnabled() || !passwordEncoder.matches(request.getPassword(), principal.getPassword())) {
            throw new BadCredentialsException("Invalid username/email or password");
        }

        String token = jwtUtil.generateToken(principal);
        String code = resolveUserCode(principal);
        return new AuthResponse(
                token,
                principal.getId(),
                principal.getUsername(),
                principal.getFullName(),
                principal.getEmail(),
                principal.getRole(),
                code
        );
    }

    public AuthResponse registerAgent(AgentRegisterRequest request) {
        AgentResponse created = agentService.registerAgent(request);
        UserPrincipal principal = userDetailsService.loadUserByIdentifierAndRole(created.getEmail(), Role.AGENT);
        String token = jwtUtil.generateToken(principal);
        return new AuthResponse(
                token,
                created.getId(),
                created.getEmail(),
                created.getFullName(),
                created.getEmail(),
                Role.AGENT,
                created.getAgentCode()
        );
    }

    public AuthResponse registerCustomer(CustomerRequest request) {
        CustomerResponse created = customerService.registerCustomer(request);
        UserPrincipal principal = userDetailsService.loadUserByIdentifierAndRole(created.getEmail(), Role.CUSTOMER);
        String token = jwtUtil.generateToken(principal);
        return new AuthResponse(
                token,
                created.getId(),
                created.getEmail(),
                created.getFullName(),
                created.getEmail(),
                Role.CUSTOMER,
                created.getCustomerCode()
        );
    }

    public Map<String, Object> getCurrentUserSummary(UserPrincipal principal) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("userId", principal.getId());
        info.put("username", principal.getUsername());
        info.put("fullName", principal.getFullName());
        info.put("email", principal.getEmail());
        info.put("role", principal.getRole());
        info.put("code", resolveUserCode(principal));
        return info;
    }

    private String resolveUserCode(UserPrincipal principal) {
        return switch (principal.getRole()) {
            case ADMIN -> adminRepository.findById(principal.getId())
                    .map(a -> "ADM-" + String.format("%03d", a.getId()))
                    .orElse("ADM");
            case AGENT -> agentRepository.findById(principal.getId())
                    .map(a -> a.getAgentCode())
                    .orElse("DSA");
            case CUSTOMER -> customerRepository.findById(principal.getId())
                    .map(c -> c.getCustomerCode())
                    .orElse("CUST");
        };
    }
}
