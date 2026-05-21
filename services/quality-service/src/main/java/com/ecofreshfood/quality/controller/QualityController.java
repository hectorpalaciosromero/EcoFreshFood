package com.ecofreshfood.quality.controller;

import com.ecofreshfood.quality.model.dto.QualityDtos;
import com.ecofreshfood.quality.model.entity.QualityAudit;
import com.ecofreshfood.quality.service.QualityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quality")
@RequiredArgsConstructor
@Tag(name = "Quality Audits", description = "Product quality inspection and traceability management")
public class QualityController {

    private final QualityService qualityService;

    @GetMapping
    @Operation(summary = "List all quality audits (Inspector/Admin)")
    public ResponseEntity<List<QualityAudit>> findAll() {
        return ResponseEntity.ok(qualityService.findAll());
    }

    @GetMapping("/pending")
    @Operation(summary = "List pending audits awaiting review")
    public ResponseEntity<List<QualityAudit>> findPending() {
        return ResponseEntity.ok(qualityService.findPendingAudits());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get audit by ID")
    public ResponseEntity<QualityAudit> findById(@PathVariable Long id) {
        return ResponseEntity.ok(qualityService.findById(id));
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "Get all audits for a specific product")
    public ResponseEntity<List<QualityAudit>> findByProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(qualityService.findByProductId(productId));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get quality audit statistics (Admin)")
    public ResponseEntity<QualityDtos.QualityStatsResponse> getStats() {
        return ResponseEntity.ok(qualityService.getStats());
    }

    @PostMapping
    @Operation(summary = "Register a new quality audit (Inspector)")
    public ResponseEntity<QualityAudit> create(@RequestBody QualityAudit audit) {
        return ResponseEntity.status(HttpStatus.CREATED).body(qualityService.createAudit(audit));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update audit details (Inspector)")
    public ResponseEntity<QualityAudit> update(@PathVariable Long id, @RequestBody QualityAudit audit) {
        return ResponseEntity.ok(qualityService.updateAudit(id, audit));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a PENDING audit (Inspector)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        qualityService.deleteAudit(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/approve")
    @Operation(summary = "Approve audit — product becomes visible in e-commerce (Inspector)")
    public ResponseEntity<QualityAudit> approve(@PathVariable Long id) {
        return ResponseEntity.ok(qualityService.approveAudit(id));
    }

    @PatchMapping("/{id}/reject")
    @Operation(summary = "Reject audit — product is blocked from e-commerce (Inspector)")
    public ResponseEntity<QualityAudit> reject(@PathVariable Long id, @RequestParam String reason) {
        return ResponseEntity.ok(qualityService.rejectAudit(id, reason));
    }
}
