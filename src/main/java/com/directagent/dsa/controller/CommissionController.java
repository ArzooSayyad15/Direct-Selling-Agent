package com.directagent.dsa.controller;

import com.directagent.dsa.dto.AgentCommissionSummaryResponse;
import com.directagent.dsa.dto.CommissionResponse;
import com.directagent.dsa.entity.CommissionStatus;
import com.directagent.dsa.security.UserPrincipal;
import com.directagent.dsa.service.CommissionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for agent commission calculations, tracking, and summaries.
 */
@RestController
@RequestMapping("/api/commissions")
public class CommissionController {

    private final CommissionService commissionService;

    public CommissionController(CommissionService commissionService) {
        this.commissionService = commissionService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<List<CommissionResponse>> listCommissions(
            @RequestParam(required = false) Long agentId,
            @RequestParam(required = false) CommissionStatus status,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(commissionService.getCommissions(agentId, status, principal));
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<List<AgentCommissionSummaryResponse>> getCommissionSummary(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(commissionService.getAgentCommissionSummaries(principal));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<CommissionResponse> getCommission(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(commissionService.getCommissionById(id, principal));
    }

    @PostMapping("/calculate/{applicationId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CommissionResponse> calculateCommission(@PathVariable Long applicationId) {
        return ResponseEntity.ok(commissionService.calculateOrGetForApplication(applicationId));
    }

    @RequestMapping(value = "/{id}/pay", method = {RequestMethod.PUT, RequestMethod.PATCH})
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CommissionResponse> markCommissionPaid(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> payload
    ) {
        String remarks = payload != null ? payload.get("remarks") : null;
        return ResponseEntity.ok(commissionService.markAsPaid(id, remarks));
    }
}
