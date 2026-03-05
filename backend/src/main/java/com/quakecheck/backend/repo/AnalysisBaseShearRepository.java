package com.quakecheck.backend.repo;

import com.quakecheck.backend.domain.AnalysisBaseShear;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AnalysisBaseShearRepository extends JpaRepository<AnalysisBaseShear, UUID> {
    List<AnalysisBaseShear> findAllByAnalysis_Id(UUID analysisId);
    void deleteAllByAnalysis_Id(UUID analysisId);
}