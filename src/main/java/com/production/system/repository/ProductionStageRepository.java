package com.production.system.repository;

import com.production.system.model.ProductionStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductionStageRepository extends JpaRepository<ProductionStage, Long> {
}
