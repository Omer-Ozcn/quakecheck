package com.quakecheck.backend.api.dto;

import java.util.UUID;

public record ProjectDto(
        UUID id,
        String name
) {}