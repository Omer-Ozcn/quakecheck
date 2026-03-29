package com.quakecheck.backend.api.dto;

import java.util.UUID;

public record AnalysisDto(
        UUID id,
        UUID projectId,
        String status,
        String originalFilename
) {}