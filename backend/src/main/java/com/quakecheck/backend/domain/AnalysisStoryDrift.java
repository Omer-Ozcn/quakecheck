package com.quakecheck.backend.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "analysis_story_drifts")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class AnalysisStoryDrift {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "analysis_id")
    private Analysis analysis;

    @Column(nullable = false)
    private String story;

    @Column(nullable = false)
    private String combo;

    @Column(name = "drift_ratio", nullable = false, precision = 12, scale = 6)
    private BigDecimal driftRatio;
}