package com.quakecheck.backend.api;

import com.quakecheck.backend.api.dto.*;
import com.quakecheck.backend.domain.AnalysisBaseShear;
import com.quakecheck.backend.domain.Finding;
import com.quakecheck.backend.domain.Project;
import com.quakecheck.backend.service.AnalysisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class QuakeCheckController {

    private final AnalysisService analysisService;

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

    @PostMapping(
            value = "/projects/{projectId}/analyses/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public AnalysisDto upload(@PathVariable UUID projectId,
                              @RequestParam("file") MultipartFile file) throws IOException {
        var a = analysisService.upload(projectId, file);
        return new AnalysisDto(
                a.getId(),
                a.getProject().getId(),
                a.getStatus().name(),
                a.getOriginalFilename()
        );
    }

    @PostMapping("/analyses/{analysisId}/parse-mock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void parseMock(@PathVariable UUID analysisId) {
        analysisService.parseMock(analysisId);
    }

    @PostMapping("/analyses/{analysisId}/parse")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void parseZip(@PathVariable UUID analysisId) {
        analysisService.parseZip(analysisId);
    }

    @PutMapping("/analyses/{analysisId}/settings")
    public AnalysisSettingsDto upsertSettings(@PathVariable UUID analysisId,
                                              @Valid @RequestBody AnalysisSettingsDto dto) {
        return analysisService.upsertSettings(analysisId, dto);
    }

    @PostMapping("/analyses/{analysisId}/checks/run")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void runChecks(@PathVariable UUID analysisId) {
        analysisService.runTbdyChecks(analysisId);
    }

    @GetMapping("/analyses/{analysisId}/findings")
    public List<FindingDto> findings(@PathVariable UUID analysisId) {
        List<Finding> list = analysisService.listFindings(analysisId);

        return list.stream()
                .map(f -> new FindingDto(
                        f.getId(),
                        f.getSeverity().name(),
                        f.getStatus(),
                        f.getCode(),
                        f.getTbdyReference(),
                        f.getFormulaText(),
                        f.getCheckGroup(),
                        f.getTitle(),
                        f.getRecommendation(),
                        f.getEvidenceJson()
                ))
                .toList();
    }

    @GetMapping("/analyses/{analysisId}/base-shear")
    public List<BaseShearDto> baseShear(@PathVariable UUID analysisId) {
        List<AnalysisBaseShear> rows = analysisService.listBaseShear(analysisId);

        return rows.stream()
                .map(r -> new BaseShearDto(
                        r.getLoadCase(),
                        r.getBaseShearKn(),
                        r.getScaleFactor()
                ))
                .toList();
    }
}