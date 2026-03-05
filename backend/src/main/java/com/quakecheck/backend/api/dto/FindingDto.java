package com.quakecheck.backend.api.dto;

import java.util.Map;
import java.util.UUID;

public record FindingDto(
        UUID id,
        String severity,
        String code,
        String title,
        String recommendation,
        Map<String, Object> evidence
) {}