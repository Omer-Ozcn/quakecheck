package com.quakecheck.backend.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "analysis_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalysisSettings {

    @Id
    @Column(name = "analysis_id", columnDefinition = "uuid")
    private UUID analysisId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "analysis_id")
    private Analysis analysis;

    @Column(name = "hazard_level", nullable = false)
    private String hazardLevel;

    @Column(name = "soil_class", nullable = false)
    private String soilClass;

    @Column(name = "importance_factor", nullable = false)
    private BigDecimal importanceFactor;

    @Column(name = "system_type", nullable = false)
    private String systemType;

    @Column(name = "r_factor", nullable = false)
    private BigDecimal rFactor;

    @Column(name = "drift_limit", nullable = false)
    private BigDecimal driftLimit;

    @Column(name = "equivalent_base_shear_x", precision = 12, scale = 2)
    private BigDecimal equivalentBaseShearX;

    @Column(name = "equivalent_base_shear_y", precision = 12, scale = 2)
    private BigDecimal equivalentBaseShearY;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        var now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;

        if (hazardLevel == null) hazardLevel = "DD2";
        if (soilClass == null) soilClass = "ZC";
        if (importanceFactor == null) importanceFactor = new BigDecimal("1.00");
        if (systemType == null) systemType = "DUAL";
        if (rFactor == null) rFactor = new BigDecimal("7.00");
        if (driftLimit == null) driftLimit = new BigDecimal("0.0200");
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}