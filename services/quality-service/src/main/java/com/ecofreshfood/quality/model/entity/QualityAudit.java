package com.ecofreshfood.quality.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * QualityAudit represents an inspector's evaluation of a product batch.
 * This is the core traceability record of EcoFreshFood.
 */
@Entity
@Table(name = "quality_audits")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class QualityAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String batchCode; // e.g., "BATCH-2024-001"

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false, length = 200)
    private String productName;

    @Column(nullable = false, length = 200)
    private String supplierName;

    @Column(nullable = false, length = 300)
    private String origin;

    @Column(nullable = false)
    private LocalDate harvestDate;

    @Column(nullable = false)
    private LocalDate receptionDate;

    // Quality metrics
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal temperatureOnArrival; // Celsius

    @Column(nullable = false, length = 20)
    private String freshnessGrade; // A, B, C, D

    @Column(nullable = false)
    private Integer quantityReceived;

    @Column(nullable = false)
    private Integer quantityApproved;

    @Column(nullable = false)
    private Integer quantityRejected;

    @Column(columnDefinition = "TEXT")
    private String observations;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AuditResult result = AuditResult.PENDING;

    @Column(nullable = false)
    private Long inspectorId;

    @Column(nullable = false, length = 150)
    private String inspectorEmail;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime reviewedAt;

    public enum AuditResult {
        PENDING, APPROVED, REJECTED, PARTIAL
    }
}
