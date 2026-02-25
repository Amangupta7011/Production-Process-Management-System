package com.production.system.controller;

import com.production.system.model.Part;
import com.production.system.model.ProductionStage;
import com.production.system.model.QualityAudit;
import com.production.system.service.ProductionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/production")
public class ProductionController {

    private final ProductionService productionService;

    public ProductionController(ProductionService productionService) {
        this.productionService = productionService;
    }

    // ==========================================
    // Core Parts Application Interface
    // ==========================================

    @PostMapping("/parts")
    public ResponseEntity<Part> createPart(@RequestBody Part part) {
        return ResponseEntity.ok(productionService.createPart(part));
    }

    @GetMapping("/parts")
    public ResponseEntity<List<Part>> getAllParts() {
        return ResponseEntity.ok(productionService.getAllParts());
    }

    @GetMapping("/parts/{id}")
    public ResponseEntity<Part> getPart(@PathVariable Long id) {
        return ResponseEntity.ok(productionService.getPartById(id));
    }

    // ==========================================
    // Production Stage Logistics API
    // ==========================================

    @PostMapping("/parts/{partId}/stages")
    public ResponseEntity<ProductionStage> addStage(@PathVariable Long partId, @RequestBody ProductionStage stage) {
        return ResponseEntity.ok(productionService.addProductionStage(partId, stage));
    }

    @PutMapping("/stages/{stageId}/status")
    public ResponseEntity<ProductionStage> updateStageStatus(@PathVariable Long stageId, @RequestParam String status) {
        return ResponseEntity.ok(productionService.updateStageStatus(stageId, status));
    }

    // ==========================================
    // Quality & Audit Endpoints
    // ==========================================

    @PostMapping("/parts/{partId}/audits")
    public ResponseEntity<QualityAudit> logAudit(@PathVariable Long partId, @RequestBody QualityAudit audit) {
        return ResponseEntity.ok(productionService.logQualityAudit(partId, audit));
    }
}
