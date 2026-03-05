package com.quakecheck.backend.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "analysis_base_shear")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class AnalysisBaseShear {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_id")
    private Analysis analysis;

    @Column(name = "load_case", nullable = false, length = 50)
    private String loadCase;

    @Column(name = "base_shear_kn", nullable = false, precision = 18, scale = 6)
    private BigDecimal baseShearKn;

    @Column(name = "scale_factor", nullable = false, precision = 18, scale = 6)
    private BigDecimal scaleFactor;
}