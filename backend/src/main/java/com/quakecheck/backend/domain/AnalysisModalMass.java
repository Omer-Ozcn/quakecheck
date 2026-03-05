package com.quakecheck.backend.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "analysis_modal_mass")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class AnalysisModalMass {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "analysis_id")
    private Analysis analysis;

    @Column(nullable = false)
    private Integer mode;

    @Column(name = "period_sec", nullable = false, precision = 12, scale = 6)
    private BigDecimal periodSec;

    @Column(nullable = false, precision = 12, scale = 6)
    private BigDecimal ux;

    @Column(nullable = false, precision = 12, scale = 6)
    private BigDecimal uy;
}