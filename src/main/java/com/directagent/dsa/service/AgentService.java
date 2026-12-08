package com.directagent.dsa.service;

import com.directagent.dsa.dto.AgentRegisterRequest;
import com.directagent.dsa.dto.AgentResponse;
import com.directagent.dsa.dto.AgentUpdateRequest;
import com.directagent.dsa.entity.Agent;
import com.directagent.dsa.entity.AgentStatus;
import com.directagent.dsa.entity.Role;
import com.directagent.dsa.exception.DuplicateResourceException;
import com.directagent.dsa.exception.ResourceNotFoundException;
import com.directagent.dsa.repository.AgentRepository;
import com.directagent.dsa.security.UserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Business service for managing Direct Selling Agents (DSAs).
 */
@Service
public class AgentService {

    private final AgentRepository agentRepository;
    private final PasswordEncoder passwordEncoder;

    public AgentService(AgentRepository agentRepository, PasswordEncoder passwordEncoder) {
        this.agentRepository = agentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AgentResponse registerAgent(AgentRegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (agentRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An agent with email " + email + " already exists");
        }

        Agent agent = new Agent();
        agent.setAgentCode(generateUniqueAgentCode());
        agent.setFullName(request.getFullName().trim());
        agent.setEmail(email);
        agent.setPassword(passwordEncoder.encode(request.getPassword()));
        agent.setPhone(request.getPhone().trim());
        agent.setCity(trimOrNull(request.getCity()));
        agent.setState(trimOrNull(request.getState()));
        agent.setBranchName(trimOrNull(request.getBranchName()));
        agent.setCommissionRate(request.getCommissionRate() != null
                ? request.getCommissionRate()
                : new BigDecimal("1.50"));
        agent.setStatus(AgentStatus.ACTIVE);
        agent.setRole(Role.AGENT);

        return toResponse(agentRepository.save(agent));
    }

    @Transactional(readOnly = true)
    public List<AgentResponse> getAllAgents(String keyword, AgentStatus status) {
        return agentRepository.searchAgents(keyword, status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AgentResponse getAgentById(Long id, UserPrincipal currentUser) {
        if (currentUser.getRole() == Role.AGENT && !currentUser.getId().equals(id)) {
            throw new AccessDeniedException("Agents can only view their own profile");
        }
        Agent agent = findAgentOrThrow(id);
        return toResponse(agent);
    }

    @Transactional
    public AgentResponse updateAgent(Long id, AgentUpdateRequest request, UserPrincipal currentUser) {
        if (currentUser.getRole() == Role.AGENT && !currentUser.getId().equals(id)) {
            throw new AccessDeniedException("Agents can only update their own profile");
        }

        Agent agent = findAgentOrThrow(id);
        agent.setFullName(request.getFullName().trim());
        agent.setPhone(request.getPhone().trim());
        agent.setCity(trimOrNull(request.getCity()));
        agent.setState(trimOrNull(request.getState()));
        agent.setBranchName(trimOrNull(request.getBranchName()));

        if (currentUser.getRole() == Role.ADMIN) {
            if (request.getCommissionRate() != null) {
                agent.setCommissionRate(request.getCommissionRate());
            }
            if (request.getStatus() != null) {
                agent.setStatus(request.getStatus());
            }
        }

        return toResponse(agentRepository.save(agent));
    }

    @Transactional
    public void deleteAgent(Long id) {
        Agent agent = findAgentOrThrow(id);
        agentRepository.delete(agent);
    }

    public Agent findAgentOrThrow(Long id) {
        return agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with ID: " + id));
    }

    public AgentResponse toResponse(Agent agent) {
        AgentResponse dto = new AgentResponse();
        dto.setId(agent.getId());
        dto.setAgentCode(agent.getAgentCode());
        dto.setFullName(agent.getFullName());
        dto.setEmail(agent.getEmail());
        dto.setPhone(agent.getPhone());
        dto.setCity(agent.getCity());
        dto.setState(agent.getState());
        dto.setBranchName(agent.getBranchName());
        dto.setCommissionRate(agent.getCommissionRate());
        dto.setStatus(agent.getStatus());
        dto.setRole(agent.getRole());
        dto.setCreatedAt(agent.getCreatedAt());
        dto.setUpdatedAt(agent.getUpdatedAt());
        return dto;
    }

    private String generateUniqueAgentCode() {
        long next = agentRepository.count() + 1001;
        String candidate = "DSA-" + next;
        while (agentRepository.existsByAgentCodeIgnoreCase(candidate)) {
            candidate = "DSA-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        }
        return candidate;
    }

    private String trimOrNull(String val) {
        return val != null && !val.trim().isEmpty() ? val.trim() : null;
    }
}
