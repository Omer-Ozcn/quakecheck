package com.quakecheck.backend.repo;

import com.quakecheck.backend.domain.AnalysisStoryDrift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AnalysisStoryDriftRepository extends JpaRepository<AnalysisStoryDrift, UUID> {
    List<AnalysisStoryDrift> findAllByAnalysis_Id(UUID analysisId);
    void deleteAllByAnalysis_Id(UUID analysisId);
}