package com.production.system.service;

import com.production.system.model.Part;
import com.production.system.model.ProductionStage;
import com.production.system.model.QualityAudit;
import com.production.system.repository.PartRepository;
import com.production.system.repository.ProductionStageRepository;
import com.production.system.repository.QualityAuditRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductionService {

    private final PartRepository partRepository;
    private final ProductionStageRepository stageRepository;
    private final QualityAuditRepository auditRepository;

    public ProductionService(PartRepository partRepository, ProductionStageRepository stageRepository,
            QualityAuditRepository auditRepository) {
        this.partRepository = partRepository;
        this.stageRepository = stageRepository;
        this.auditRepository = auditRepository;
    }

    // --- Part Management ---
    public Part createPart(Part part) {
        part.setStatus("DESIGN");
        return partRepository.save(part);
    }

    public List<Part> getAllParts() {
        return partRepository.findAll();
    }

    public Part getPartById(Long id) {
        return partRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Part not found with id: " + id));
    }

    // --- Production Stage Management ---
    @Transactional
    public ProductionStage addProductionStage(Long partId, ProductionStage stage) {
        Part part = getPartById(partId);

        // Link stage to part
        stage.setPart(part);
        stage.setStartTime(LocalDateTime.now());
        stage.setStatus("IN_PROGRESS");

        // Update part status to reflect it's now in production
        part.setStatus("IN_PRODUCTION");
        partRepository.save(part);

        return stageRepository.save(stage);
    }

    @Transactional
    public ProductionStage updateStageStatus(Long stageId, String status) {
        ProductionStage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new RuntimeException("Production Stage not found"));

        stage.setStatus(status);
        if ("COMPLETED".equalsIgnoreCase(status) || "FAILED".equalsIgnoreCase(status)) {
            stage.setEndTime(LocalDateTime.now());
        }

        return stageRepository.save(stage);
    }

    // --- Quality Audit Management ---
    @Transactional
    public QualityAudit logQualityAudit(Long partId, QualityAudit audit) {
        Part part = getPartById(partId);

        audit.setPart(part);
        audit.setAuditTime(LocalDateTime.now());

        // Auto-update part status based on audit result
        if ("PASS".equalsIgnoreCase(audit.getResult())) {
            part.setStatus("APPROVED_FOR_DELIVERY");
        } else {
            part.setStatus("FAILED_QUALITY_CHECK");
        }
        partRepository.save(part);

        return auditRepository.save(audit);
    }
}
