package com.quakecheck.backend.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "analyses")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Analysis {
    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "project_id")
    private Project project;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnalysisStatus status;

    @Column(name="original_filename", nullable = false)
    private String originalFilename;

    @Column(name="storage_path", nullable = false)
    private String storagePath;

    @Column(name="created_at", nullable = false)
    private OffsetDateTime createdAt;
}