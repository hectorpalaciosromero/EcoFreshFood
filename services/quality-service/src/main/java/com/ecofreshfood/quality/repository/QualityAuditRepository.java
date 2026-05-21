package com.ecofreshfood.quality.repository;

import com.ecofreshfood.quality.model.entity.QualityAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QualityAuditRepository extends JpaRepository<QualityAudit, Long> {

    List<QualityAudit> findAllByOrderByCreatedAtDesc();

    List<QualityAudit> findByProductIdOrderByCreatedAtDesc(Long productId);

    List<QualityAudit> findByResult(QualityAudit.AuditResult result);

    long countByResult(QualityAudit.AuditResult result);
}
