package com.iqbalmz.policysuite.policy.api;

import java.net.URI;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {
    private final PolicyService policyService;

    public PolicyController (PolicyService policyService) {
        this.policyService = policyService;
    }

    @PostMapping
    public ResponseEntity<PolicyResponse> create(
        @Valid @RequestBody CreatePolicyRequest request
    ) {
        PolicyResponse response = policyService.create(request);
        return ResponseEntity.created(URI.create("/api/policies/" + response.id())).body(response);
    }
    
    @GetMapping("/{id}")
    public PolicyResponse get(@PathVariable UUID id) {
        return policyService.get(id);
    }
    
    @PutMapping("/{id}")
    public PolicyResponse update(
        @PathVariable UUID id,
        @Valid @RequestBody UpdatePolicyRequest request
    ) {
        return policyService.update(id, request);
    }
}
