package com.quakecheck.backend.api.dto;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Transactional
public record AnalysisSettingsDto(
        @NotBlank String hazardLevel,     // "DD2"
        @NotBlank String soilClass,        // "ZC"
        @NotNull  @DecimalMin("0.50") @DecimalMax("5.00") BigDecimal importanceFactor, // I
        @NotBlank String systemType,       // "FRAME" | "DUAL" | "WALL"
        @NotNull  @DecimalMin("1.00") @DecimalMax("20.00") BigDecimal rFactor,
        @NotNull  @DecimalMin("0.0010") @DecimalMax("0.1000") BigDecimal driftLimit
) {}