package com.quakecheck.backend.api;

import com.quakecheck.backend.api.dto.*;
import com.quakecheck.backend.domain.Finding;
import com.quakecheck.backend.domain.Project;
import com.quakecheck.backend.service.AnalysisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.quakecheck.backend.api.dto.BaseShearDto;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class QuakeCheckController {

    private final AnalysisService analysisService;

    // ---------- Projects ----------
    @PostMapping("/projects")
    public ProjectDto createProject(@Valid @RequestBody CreateProjectRequest req) {
        Project p = analysisService.createProject(req.name());
        return new ProjectDto(p.getId(), p.getName());
    }

    @GetMapping("/projects")
    public List<ProjectDto> listProjects() {
        return analysisService.listProjects()
                .stream()
                .map(p -> new ProjectDto(p.getId(), p.getName()))
                .toList();
    }

    // ---------- Analyses ----------
    @PostMapping(
            value = "/projects/{projectId}/analyses/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public AnalysisDto upload(
            @PathVariable UUID projectId,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        var a = analysisService.upload(projectId, file);
        return new AnalysisDto(
                a.getId(),
                a.getProject().getId(),
                a.getStatus().name(),
                a.getOriginalFilename()
        );
    }

    // ---------- Parse (mock) ----------
    @PostMapping("/analyses/{analysisId}/parse-mock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void parseMock(@PathVariable UUID analysisId) {
        analysisService.parseMock(analysisId);
    }

    // ---------- Parse (real zip) ----------
    @PostMapping("/analyses/{analysisId}/parse")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void parse(@PathVariable UUID analysisId) {
        analysisService.parseZip(analysisId);
    }

    // ---------- Settings (TBDY) ----------
    @PutMapping("/analyses/{analysisId}/settings")
    public AnalysisSettingsDto upsertSettings(
            @PathVariable UUID analysisId,
            @Valid @RequestBody AnalysisSettingsDto dto
    ) {
        return analysisService.upsertSettings(analysisId, dto);
    }

    // ---------- Run checks (TBDY) ----------
    @PostMapping("/analyses/{analysisId}/run-tbdy")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void runTbdy(@PathVariable UUID analysisId) {
        analysisService.runTbdyChecks(analysisId);
    }

    // ---------- Findings ----------
    @GetMapping("/analyses/{analysisId}/findings")
    public List<FindingDto> findings(@PathVariable UUID analysisId) {
        List<Finding> list = analysisService.listFindings(analysisId);
        return list.stream()
                .map(f -> new FindingDto(
                        f.getId(),
                        f.getSeverity().name(),
                        f.getCode(),
                        f.getTitle(),
                        f.getRecommendation(),
                        f.getEvidenceJson()
                ))
                .toList();
    }
    @GetMapping("/analyses/{analysisId}/base-shear")
    public List<BaseShearDto> baseShear(@PathVariable UUID analysisId) {
        return analysisService.listBaseShear(analysisId)
                .stream()
                .map(r -> new BaseShearDto(
                        r.loadCase(),
                        r.baseShearKn(),
                        r.scaleFactor()
                ))
                .toList();
    }
}