package com.quakecheck.backend.api.dto;

import java.math.BigDecimal;

public record BaseShearDto(
        String loadCase,
        BigDecimal baseShearKn,
        BigDecimal scaleFactor
) {}