package com.quakecheck.backend.repo;

import com.quakecheck.backend.domain.AnalysisTorsion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AnalysisTorsionRepository extends JpaRepository<AnalysisTorsion, UUID> {
    List<AnalysisTorsion> findAllByAnalysis_Id(UUID analysisId);
    void deleteAllByAnalysis_Id(UUID analysisId);
}