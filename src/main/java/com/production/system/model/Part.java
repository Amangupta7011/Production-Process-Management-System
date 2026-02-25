package com.production.system.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "parts")
public class Part {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;

    // Status can be: DESIGN, IN_PRODUCTION, QUALITY_CHECK, DELIVERED, etc.
    private String status;

    // A Part goes through multiple production stages
    @OneToMany(mappedBy = "part", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<ProductionStage> stages;

    // A Part can have multiple quality audits (e.g. initial, final)
    @OneToMany(mappedBy = "part", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<QualityAudit> audits;

    public Part() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<ProductionStage> getStages() {
        return stages;
    }

    public void setStages(List<ProductionStage> stages) {
        this.stages = stages;
    }

    public List<QualityAudit> getAudits() {
        return audits;
    }

    public void setAudits(List<QualityAudit> audits) {
        this.audits = audits;
    }
}
