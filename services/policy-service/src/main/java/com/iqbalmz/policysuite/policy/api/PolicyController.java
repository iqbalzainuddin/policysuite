package com.iqbalmz.policysuite.policy.api;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;


@RestController
@RequestMapping("/api/policies")
public class PolicyController {
    private final PolicyService policyService;

    public PolicyController (PolicyService policyService) {
        this.policyService = policyService;
    }

    @GetMapping
    public List<PolicyResponse> list(
        @RequestParam(required = false) Instant from,
        @RequestParam(required = false) Instant to,
        @RequestParam(required = false) Instant afterCreatedAt,
        @RequestParam(required = false) UUID afterId,
        @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit
    ) {
        return policyService.list(from, to, afterCreatedAt, afterId, limit);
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
