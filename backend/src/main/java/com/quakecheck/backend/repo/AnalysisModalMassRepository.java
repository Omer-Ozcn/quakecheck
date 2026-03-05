package com.quakecheck.backend.repo;

import com.quakecheck.backend.domain.AnalysisModalMass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AnalysisModalMassRepository extends JpaRepository<AnalysisModalMass, UUID> {
    List<AnalysisModalMass> findAllByAnalysis_Id(UUID analysisId);
    void deleteAllByAnalysis_Id(UUID analysisId);
}