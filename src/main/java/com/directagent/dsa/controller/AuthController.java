package com.directagent.dsa.controller;

import com.directagent.dsa.dto.AgentRegisterRequest;
import com.directagent.dsa.dto.AuthResponse;
import com.directagent.dsa.dto.CustomerRequest;
import com.directagent.dsa.dto.LoginRequest;
import com.directagent.dsa.entity.Role;
import com.directagent.dsa.security.UserPrincipal;
import com.directagent.dsa.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST endpoints for authentication, role-specific login, and agent/customer registration.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/admin/login")
    public ResponseEntity<AuthResponse> adminLogin(@Valid @RequestBody LoginRequest request) {
        request.setRole(Role.ADMIN);
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/agent/login")
    public ResponseEntity<AuthResponse> agentLogin(@Valid @RequestBody LoginRequest request) {
        request.setRole(Role.AGENT);
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/customer/login")
    public ResponseEntity<AuthResponse> customerLogin(@Valid @RequestBody LoginRequest request) {
        request.setRole(Role.CUSTOMER);
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/agent/register")
    public ResponseEntity<AuthResponse> registerAgent(@Valid @RequestBody AgentRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerAgent(request));
    }

    @PostMapping("/customer/register")
    public ResponseEntity<AuthResponse> registerCustomer(@Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerCustomer(request));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> currentUser(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(authService.getCurrentUserSummary(principal));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }
}
