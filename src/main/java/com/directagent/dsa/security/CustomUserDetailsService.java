package com.directagent.dsa.security;

import com.directagent.dsa.entity.Admin;
import com.directagent.dsa.entity.Agent;
import com.directagent.dsa.entity.AgentStatus;
import com.directagent.dsa.entity.Customer;
import com.directagent.dsa.entity.Role;
import com.directagent.dsa.repository.AdminRepository;
import com.directagent.dsa.repository.AgentRepository;
import com.directagent.dsa.repository.CustomerRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Loads Admin, Agent, or Customer credentials for Spring Security authentication.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;
    private final AgentRepository agentRepository;
    private final CustomerRepository customerRepository;

    public CustomUserDetailsService(
            AdminRepository adminRepository,
            AgentRepository agentRepository,
            CustomerRepository customerRepository
    ) {
        this.adminRepository = adminRepository;
        this.agentRepository = agentRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        Optional<UserPrincipal> admin = findAdmin(identifier);
        if (admin.isPresent()) {
            return admin.get();
        }
        Optional<UserPrincipal> agent = findAgent(identifier);
        if (agent.isPresent()) {
            return agent.get();
        }
        Optional<UserPrincipal> customer = findCustomer(identifier);
        if (customer.isPresent()) {
            return customer.get();
        }
        throw new UsernameNotFoundException("No account found for identifier: " + identifier);
    }

    public UserPrincipal loadUserByIdentifierAndRole(String identifier, Role role) {
        if (role == null) {
            return (UserPrincipal) loadUserByUsername(identifier);
        }
        return switch (role) {
            case ADMIN -> findAdmin(identifier)
                    .orElseThrow(() -> new UsernameNotFoundException("Admin account not found: " + identifier));
            case AGENT -> findAgent(identifier)
                    .orElseThrow(() -> new UsernameNotFoundException("Agent account not found: " + identifier));
            case CUSTOMER -> findCustomer(identifier)
                    .orElseThrow(() -> new UsernameNotFoundException("Customer account not found: " + identifier));
        };
    }

    private Optional<UserPrincipal> findAdmin(String identifier) {
        return adminRepository.findByUsernameIgnoreCase(identifier)
                .or(() -> adminRepository.findByEmailIgnoreCase(identifier))
                .map(this::toPrincipal);
    }

    private Optional<UserPrincipal> findAgent(String identifier) {
        return agentRepository.findByEmailIgnoreCase(identifier)
                .or(() -> agentRepository.findByAgentCodeIgnoreCase(identifier))
                .map(this::toPrincipal);
    }

    private Optional<UserPrincipal> findCustomer(String identifier) {
        return customerRepository.findByEmailIgnoreCase(identifier)
                .or(() -> customerRepository.findByCustomerCodeIgnoreCase(identifier))
                .map(this::toPrincipal);
    }

    private UserPrincipal toPrincipal(Admin admin) {
        return new UserPrincipal(
                admin.getId(),
                admin.getUsername(),
                admin.getFullName(),
                admin.getEmail(),
                admin.getPassword(),
                Role.ADMIN,
                Boolean.TRUE.equals(admin.getActive())
        );
    }

    private UserPrincipal toPrincipal(Agent agent) {
        return new UserPrincipal(
                agent.getId(),
                agent.getEmail(),
                agent.getFullName(),
                agent.getEmail(),
                agent.getPassword(),
                Role.AGENT,
                agent.getStatus() == AgentStatus.ACTIVE
        );
    }

    private UserPrincipal toPrincipal(Customer customer) {
        return new UserPrincipal(
                customer.getId(),
                customer.getEmail(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPassword(),
                Role.CUSTOMER,
                true
        );
    }
}
