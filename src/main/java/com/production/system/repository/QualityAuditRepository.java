package com.production.system.repository;

import com.production.system.model.QualityAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QualityAuditRepository extends JpaRepository<QualityAudit, Long> {
}
