package com.quakecheck.backend.service;

import com.quakecheck.backend.api.dto.AnalysisSettingsDto;
import com.quakecheck.backend.domain.*;
import com.quakecheck.backend.repo.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.*;
import java.time.OffsetDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AnalysisService {

    private final ProjectRepository projectRepository;
    private final AnalysisRepository analysisRepository;
    private final FindingRepository findingRepository;

    private final AnalysisSettingsRepository analysisSettingsRepository;
    private final AnalysisStoryDriftRepository analysisStoryDriftRepository;
    private final AnalysisModalMassRepository analysisModalMassRepository;
    private final AnalysisBaseShearRepository analysisBaseShearRepository;
    private final AnalysisTorsionRepository analysisTorsionRepository;

    private final SapZipParseService sapZipParseService;

    @PersistenceContext
    private EntityManager em;

    public Project createProject(String name) {
        Project p = Project.builder()
                .id(UUID.randomUUID())
                .name(name)
                .createdAt(OffsetDateTime.now())
                .build();
        return projectRepository.save(p);
    }

    public List<Project> listProjects() {
        return projectRepository.findAll();
    }

    public Analysis upload(UUID projectId, MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        String fname = Optional.ofNullable(file.getOriginalFilename()).orElse("");
        if (!fname.toLowerCase().endsWith(".zip")) {
            throw new IllegalArgumentException("Only .zip allowed");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new NoSuchElementException("Project not found"));

        UUID analysisId = UUID.randomUUID();

        Path uploadsDir = Paths.get("uploads");
        Files.createDirectories(uploadsDir);

        Path target = uploadsDir.resolve(analysisId + ".zip");
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        Analysis a = Analysis.builder()
                .id(analysisId)
                .project(project)
                .status(AnalysisStatus.UPLOADED)
                .originalFilename(fname)
                .storagePath(target.toAbsolutePath().toString())
                .createdAt(OffsetDateTime.now())
                .build();

        return analysisRepository.save(a);
    }

    @Transactional
    public void parseZip(UUID analysisId) {
        Analysis analysis = analysisRepository.findById(analysisId)
                .orElseThrow(() -> new NoSuchElementException("Analysis not found"));

        sapZipParseService.parse(analysisId);

        analysis.setStatus(AnalysisStatus.PARSED);
        analysisRepository.save(analysis);
    }

    @Transactional
    public void parseMock(UUID analysisId) {
        Analysis analysis = analysisRepository.findById(analysisId)
                .orElseThrow(() -> new NoSuchElementException("Analysis not found"));

        findingRepository.deleteAll(
                findingRepository.findByAnalysis_IdOrderByCreatedAtAsc(analysisId)
        );

        List<Finding> findings = List.of(
                Finding.builder()
                        .id(UUID.randomUUID())
                        .analysis(analysis)
                        .severity(Severity.MEDIUM)
                        .code("DRIFT_CLOSE")
                        .title("Max story drift is close to limit (mock)")
                        .recommendation("Check EX/EY earthquake combinations; investigate stiffness irregularities and soft-story behavior.")
                        .tbdyReference("4.9.1")
                        .formulaText("δi / hi <= limit")
                        .checkGroup("DRIFT")
                        .status("WARN")
                        .evidenceJson(Map.of(
                                "combo", "EX+0.3EY",
                                "story", "3F",
                                "driftRatio", 0.019,
                                "limit", 0.020
                        ))
                        .createdAt(OffsetDateTime.now())
                        .build(),

                Finding.builder()
                        .id(UUID.randomUUID())
                        .analysis(analysis)
                        .severity(Severity.MEDIUM)
                        .code("MODAL_MASS")
                        .title("Modal mass participation may be insufficient (mock)")
                        .recommendation("Increase number of modes or verify mass source / diaphragm definitions; target cumulative participation threshold.")
                        .tbdyReference("4.8.2")
                        .formulaText("ΣUx, ΣUy >= 0.95")
                        .checkGroup("MODAL")
                        .status("FAIL")
                        .evidenceJson(Map.of(
                                "sumUx", 0.82,
                                "sumUy", 0.79,
                                "target", 0.95
                        ))
                        .createdAt(OffsetDateTime.now())
                        .build()
        );

        findingRepository.saveAll(findings);

        analysis.setStatus(AnalysisStatus.PARSED);
        analysisRepository.save(analysis);
    }

    public List<Finding> listFindings(UUID analysisId) {
        return findingRepository.findByAnalysis_IdOrderByCreatedAtAsc(analysisId);
    }

    public List<AnalysisBaseShear> listBaseShear(UUID analysisId) {
        return analysisBaseShearRepository.findAllByAnalysis_Id(analysisId);
    }

    @Transactional
    public AnalysisSettingsDto upsertSettings(UUID analysisId, AnalysisSettingsDto dto) {
        Analysis analysis = analysisRepository.findById(analysisId)
                .orElseThrow(() -> new NoSuchElementException("Analysis not found"));

        AnalysisSettings s = analysisSettingsRepository.findById(analysisId).orElse(null);

        if (s == null) {
            s = new AnalysisSettings();
            s.setAnalysis(analysis);
            s.setAnalysisId(analysisId);

            applySettingsDto(s, dto);

            em.persist(s);
            em.flush();
        } else {
            applySettingsDto(s, dto);
            analysisSettingsRepository.saveAndFlush(s);
        }

        return new AnalysisSettingsDto(
                s.getHazardLevel(),
                s.getSoilClass(),
                s.getImportanceFactor(),
                s.getSystemType(),
                s.getRFactor(),
                s.getDriftLimit(),
                s.getEquivalentBaseShearX(),
                s.getEquivalentBaseShearY()
        );
    }

    private void applySettingsDto(AnalysisSettings s, AnalysisSettingsDto dto) {
        s.setHazardLevel(dto.hazardLevel() != null ? dto.hazardLevel() : "DD2");
        s.setSoilClass(dto.soilClass() != null ? dto.soilClass() : "ZC");
        s.setImportanceFactor(dto.importanceFactor() != null ? dto.importanceFactor() : new BigDecimal("1.00"));
        s.setSystemType(dto.systemType() != null ? dto.systemType() : "DUAL");
        s.setRFactor(dto.rFactor() != null ? dto.rFactor() : new BigDecimal("7.00"));
        s.setDriftLimit(dto.driftLimit() != null ? dto.driftLimit() : new BigDecimal("0.0200"));
        s.setEquivalentBaseShearX(dto.equivalentBaseShearX());
        s.setEquivalentBaseShearY(dto.equivalentBaseShearY());
    }

    @Transactional
    public void runTbdyChecks(UUID analysisId) {
        Analysis analysis = analysisRepository.findById(analysisId)
                .orElseThrow(() -> new NoSuchElementException("Analysis not found"));

        AnalysisSettings settings = analysisSettingsRepository.findById(analysisId)
                .orElseThrow(() -> new IllegalStateException(
                        "Settings not found. Call PUT /api/analyses/{id}/settings first."
                ));

        findingRepository.deleteAll(
                findingRepository.findByAnalysis_IdOrderByCreatedAtAsc(analysisId)
        );

        List<Finding> newFindings = new ArrayList<>();

        // 1) Drift check
        var drifts = analysisStoryDriftRepository.findAllByAnalysis_Id(analysisId);
        if (!drifts.isEmpty()) {
            AnalysisStoryDrift max = drifts.stream()
                    .max(Comparator.comparing(AnalysisStoryDrift::getDriftRatio))
                    .orElseThrow();

            BigDecimal limit = settings.getDriftLimit();
            BigDecimal drift = max.getDriftRatio();

            if (limit != null && drift != null) {
                BigDecimal closeThreshold = limit.multiply(new BigDecimal("0.90"));

                if (drift.compareTo(limit) >= 0) {
                    Map<String, Object> ev = new HashMap<>();
                    ev.put("combo", max.getCombo());
                    ev.put("story", max.getStory());
                    ev.put("driftRatio", drift);
                    ev.put("limit", limit);
                    ev.put("closeThreshold", closeThreshold);

                    newFindings.add(Finding.builder()
                            .id(UUID.randomUUID())
                            .analysis(analysis)
                            .severity(Severity.HIGH)
                            .code("DRIFT_MAX")
                            .title("Max story drift exceeds limit")
                            .recommendation("Review earthquake combinations (EX/EY, EX±0.3EY); check stiffness irregularities, diaphragm assumptions, and soft-story behavior.")
                            .tbdyReference("4.9.1")
                            .formulaText("δi / hi <= limit")
                            .checkGroup("DRIFT")
                            .status("FAIL")
                            .evidenceJson(ev)
                            .createdAt(OffsetDateTime.now())
                            .build());

                } else if (drift.compareTo(closeThreshold) >= 0) {
                    Map<String, Object> ev = new HashMap<>();
                    ev.put("combo", max.getCombo());
                    ev.put("story", max.getStory());
                    ev.put("driftRatio", drift);
                    ev.put("limit", limit);
                    ev.put("closeThreshold", closeThreshold);

                    newFindings.add(Finding.builder()
                            .id(UUID.randomUUID())
                            .analysis(analysis)
                            .severity(Severity.MEDIUM)
                            .code("DRIFT_CLOSE")
                            .title("Max story drift is close to limit")
                            .recommendation("Drift is within 10% of the limit. Consider checking stiffness irregularities and soft-story risk; verify diaphragm assumptions and lateral system adequacy.")
                            .tbdyReference("4.9.1")
                            .formulaText("δi / hi <= limit")
                            .checkGroup("DRIFT")
                            .status("WARN")
                            .evidenceJson(ev)
                            .createdAt(OffsetDateTime.now())
                            .build());
                }
            }
        }

        // 2) Modal mass participation
        var modes = analysisModalMassRepository.findAllByAnalysis_Id(analysisId);
        if (!modes.isEmpty()) {
            BigDecimal sumUx = modes.stream()
                    .map(AnalysisModalMass::getUx)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal sumUy = modes.stream()
                    .map(AnalysisModalMass::getUy)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal target = new BigDecimal("0.95");

            if (sumUx.compareTo(target) < 0 || sumUy.compareTo(target) < 0) {
                Map<String, Object> ev = new HashMap<>();
                ev.put("sumUx", sumUx);
                ev.put("sumUy", sumUy);
                ev.put("target", target);

                newFindings.add(Finding.builder()
                        .id(UUID.randomUUID())
                        .analysis(analysis)
                        .severity(Severity.MEDIUM)
                        .code("MODAL_MASS")
                        .title("Modal mass participation may be insufficient")
                        .recommendation("Increase number of modes and verify mass source / diaphragm definitions; target cumulative participation (Ux/Uy).")
                        .tbdyReference("4.8.2")
                        .formulaText("ΣUx, ΣUy >= 0.95")
                        .checkGroup("MODAL")
                        .status("FAIL")
                        .evidenceJson(ev)
                        .createdAt(OffsetDateTime.now())
                        .build());
            }
        }

        // 3) Base shear ratio check
        var shears = analysisBaseShearRepository.findAllByAnalysis_Id(analysisId);
        if (!shears.isEmpty()) {
            BigDecimal threshold = new BigDecimal("0.80");

            for (AnalysisBaseShear s : shears) {
                if (s.getLoadCase() == null || s.getBaseShearKn() == null) {
                    continue;
                }

                BigDecimal veq = null;
                String direction = null;

                if ("EX".equalsIgnoreCase(s.getLoadCase())) {
                    veq = settings.getEquivalentBaseShearX();
                    direction = "X";
                } else if ("EY".equalsIgnoreCase(s.getLoadCase())) {
                    veq = settings.getEquivalentBaseShearY();
                    direction = "Y";
                }

                if (veq == null || veq.compareTo(BigDecimal.ZERO) == 0) {
                    continue;
                }

                BigDecimal ratio = s.getBaseShearKn()
                        .divide(veq, 4, RoundingMode.HALF_UP);

                if (ratio.compareTo(threshold) < 0) {
                    Map<String, Object> ev = new HashMap<>();
                    ev.put("loadCase", s.getLoadCase());
                    ev.put("direction", direction);
                    ev.put("vModal", s.getBaseShearKn());
                    ev.put("vEquivalent", veq);
                    ev.put("ratio", ratio);
                    ev.put("threshold", threshold);
                    ev.put("scaleFactor", s.getScaleFactor());

                    newFindings.add(Finding.builder()
                            .id(UUID.randomUUID())
                            .analysis(analysis)
                            .severity(Severity.HIGH)
                            .code("BASE_SHEAR_RATIO_LOW")
                            .title("Modal base shear is below required ratio")
                            .recommendation("Scale response spectrum results or review equivalent static base shear inputs according to TBDY requirements.")
                            .tbdyReference("4.8.4")
                            .formulaText("V_modal / V_eq >= 0.80")
                            .checkGroup("BASE_SHEAR")
                            .status("FAIL")
                            .evidenceJson(ev)
                            .createdAt(OffsetDateTime.now())
                            .build());
                } else if (s.getScaleFactor() != null && s.getScaleFactor().compareTo(BigDecimal.ONE) != 0) {
                    Map<String, Object> ev = new HashMap<>();
                    ev.put("loadCase", s.getLoadCase());
                    ev.put("direction", direction);
                    ev.put("vModal", s.getBaseShearKn());
                    ev.put("vEquivalent", veq);
                    ev.put("ratio", ratio);
                    ev.put("threshold", threshold);
                    ev.put("scaleFactor", s.getScaleFactor());

                    newFindings.add(Finding.builder()
                            .id(UUID.randomUUID())
                            .analysis(analysis)
                            .severity(Severity.LOW)
                            .code("BASE_SHEAR_SCALE")
                            .title("Base shear scale factor is not 1.0")
                            .recommendation("Verify that spectrum scaling is intentional and documented in the report.")
                            .tbdyReference("4.8.4")
                            .formulaText("Scaled modal results should satisfy equivalent base shear requirement")
                            .checkGroup("BASE_SHEAR")
                            .status("WARN")
                            .evidenceJson(ev)
                            .createdAt(OffsetDateTime.now())
                            .build());
                }
            }
        }

        // 4) Torsion / A1 irregularity
        var torsionRows = analysisTorsionRepository.findAllByAnalysis_Id(analysisId);
        if (!torsionRows.isEmpty()) {
            BigDecimal limit = new BigDecimal("1.20");

            for (AnalysisTorsion t : torsionRows) {
                if (t.getEtaBi() == null) continue;

                if (t.getEtaBi().compareTo(limit) > 0) {
                    Map<String, Object> ev = new HashMap<>();
                    ev.put("story", t.getStory());
                    ev.put("direction", t.getDirection());
                    ev.put("deltaMax", t.getDeltaMax());
                    ev.put("deltaAvg", t.getDeltaAvg());
                    ev.put("etaBi", t.getEtaBi());
                    ev.put("limit", limit);

                    newFindings.add(Finding.builder()
                            .id(UUID.randomUUID())
                            .analysis(analysis)
                            .severity(Severity.HIGH)
                            .code("TORSION_A1")
                            .title("A1 torsional irregularity detected")
                            .recommendation("Review stiffness distribution, lateral load resisting elements, center of rigidity / mass eccentricity, and diaphragm behavior.")
                            .tbdyReference("3.6.1")
                            .formulaText("ηb = Δmax / Δavg <= 1.20")
                            .checkGroup("TORSION")
                            .status("FAIL")
                            .evidenceJson(ev)
                            .createdAt(OffsetDateTime.now())
                            .build());
                }
            }
        }

        if (!newFindings.isEmpty()) {
            findingRepository.saveAll(newFindings);
        }

        analysis.setStatus(AnalysisStatus.PARSED);
        analysisRepository.save(analysis);
    }
}