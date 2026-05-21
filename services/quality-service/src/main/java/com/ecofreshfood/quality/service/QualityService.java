package com.ecofreshfood.quality.service;

import com.ecofreshfood.quality.messaging.QualityEventPublisher;
import com.ecofreshfood.quality.model.dto.QualityDtos;
import com.ecofreshfood.quality.model.entity.QualityAudit;
import com.ecofreshfood.quality.repository.QualityAuditRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;

/**
 * Quality Service - Core traceability business logic.
 * Manages the audit lifecycle: PENDING → APPROVED/REJECTED/PARTIAL.
 * Publishing events to RabbitMQ triggers product visibility in the e-commerce.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class QualityService {

    private final QualityAuditRepository auditRepository;
    private final QualityEventPublisher eventPublisher;

    // ─── CREATE AUDIT (CRUD: Create) ──────────────────────────────────────────
    public QualityAudit createAudit(QualityAudit audit) {
        audit.setResult(QualityAudit.AuditResult.PENDING);
        QualityAudit saved = auditRepository.save(audit);
        log.info("Quality audit created: batchCode={} product={} inspector={}",
                saved.getBatchCode(), saved.getProductName(), saved.getInspectorEmail());
        return saved;
    }

    // ─── READ (CRUD: Read) ────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<QualityAudit> findAll() {
        return auditRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public QualityAudit findById(Long id) {
        return auditRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Audit not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<QualityAudit> findByProductId(Long productId) {
        return auditRepository.findByProductIdOrderByCreatedAtDesc(productId);
    }

    @Transactional(readOnly = true)
    public List<QualityAudit> findPendingAudits() {
        return auditRepository.findByResult(QualityAudit.AuditResult.PENDING);
    }

    // ─── UPDATE AUDIT (CRUD: Update) ──────────────────────────────────────────
    public QualityAudit updateAudit(Long id, QualityAudit updates) {
        QualityAudit existing = findById(id);
        if (updates.getObservations() != null)       existing.setObservations(updates.getObservations());
        if (updates.getTemperatureOnArrival() != null) existing.setTemperatureOnArrival(updates.getTemperatureOnArrival());
        if (updates.getFreshnessGrade() != null)     existing.setFreshnessGrade(updates.getFreshnessGrade());
        if (updates.getQuantityApproved() != null)   existing.setQuantityApproved(updates.getQuantityApproved());
        if (updates.getQuantityRejected() != null)   existing.setQuantityRejected(updates.getQuantityRejected());
        return auditRepository.save(existing);
    }

    // ─── DELETE (CRUD: Delete) ────────────────────────────────────────────────
    public void deleteAudit(Long id) {
        QualityAudit audit = findById(id);
        if (audit.getResult() != QualityAudit.AuditResult.PENDING) {
            throw new IllegalStateException("Can only delete PENDING audits");
        }
        auditRepository.delete(audit);
        log.info("Audit deleted: id={} batchCode={}", id, audit.getBatchCode());
    }

    // ─── REVIEW ACTIONS ───────────────────────────────────────────────────────
    public QualityAudit approveAudit(Long id) {
        QualityAudit audit = findById(id);
        audit.setResult(QualityAudit.AuditResult.APPROVED);
        audit.setReviewedAt(LocalDateTime.now());
        QualityAudit saved = auditRepository.save(audit);

        // Publish event → product-service enables product, notification-service notifies
        eventPublisher.publishQualityApproved(saved.getId(), saved.getProductId(), saved.getBatchCode());
        log.info("Audit APPROVED: id={} batchCode={} product={}", id, audit.getBatchCode(), audit.getProductName());
        return saved;
    }

    public QualityAudit rejectAudit(Long id, String reason) {
        QualityAudit audit = findById(id);
        audit.setResult(QualityAudit.AuditResult.REJECTED);
        audit.setReviewedAt(LocalDateTime.now());
        if (reason != null) audit.setObservations(audit.getObservations() + " | REJECTION: " + reason);
        QualityAudit saved = auditRepository.save(audit);

        // Publish rejection event → notification-service alerts
        eventPublisher.publishQualityRejected(saved.getId(), saved.getProductId(), saved.getBatchCode(), reason);
        log.warn("Audit REJECTED: id={} batchCode={} reason={}", id, audit.getBatchCode(), reason);
        return saved;
    }

    @Transactional(readOnly = true)
    public QualityDtos.QualityStatsResponse getStats() {
        return QualityDtos.QualityStatsResponse.builder()
                .totalAudits(auditRepository.count())
                .approved(auditRepository.countByResult(QualityAudit.AuditResult.APPROVED))
                .rejected(auditRepository.countByResult(QualityAudit.AuditResult.REJECTED))
                .pending(auditRepository.countByResult(QualityAudit.AuditResult.PENDING))
                .build();
    }
}

