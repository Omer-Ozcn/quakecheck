package com.quakecheck.backend.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "analysis_torsion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalysisTorsion {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "analysis_id")
    private Analysis analysis;

    @Column(nullable = false, length = 50)
    private String story;

    @Column(nullable = false, length = 10)
    private String direction;

    @Column(name = "delta_max", nullable = false, precision = 12, scale = 6)
    private BigDecimal deltaMax;

    @Column(name = "delta_avg", nullable = false, precision = 12, scale = 6)
    private BigDecimal deltaAvg;

    @Column(name = "eta_bi", nullable = false, precision = 12, scale = 6)
    private BigDecimal etaBi;
}