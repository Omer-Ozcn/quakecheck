package com.quakecheck.backend.repo;

import com.quakecheck.backend.domain.Analysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AnalysisRepository extends JpaRepository<Analysis, UUID> {}