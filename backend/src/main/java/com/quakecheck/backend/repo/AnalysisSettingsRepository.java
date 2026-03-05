package com.quakecheck.backend.repo;

import com.quakecheck.backend.domain.AnalysisSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AnalysisSettingsRepository extends JpaRepository<AnalysisSettings, UUID> {}