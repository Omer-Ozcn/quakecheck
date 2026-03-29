package com.quakecheck.backend.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record AnalysisSettingsDto(
        @NotBlank String hazardLevel,
        @NotBlank String soilClass,
        @NotNull @DecimalMin("0.50") @DecimalMax("5.00") BigDecimal importanceFactor,
        @NotBlank String systemType,
        @NotNull @DecimalMin("1.00") @DecimalMax("20.00") BigDecimal rFactor,
        @NotNull @DecimalMin("0.0010") @DecimalMax("0.1000") BigDecimal driftLimit,
        BigDecimal equivalentBaseShearX,
        BigDecimal equivalentBaseShearY
) {}