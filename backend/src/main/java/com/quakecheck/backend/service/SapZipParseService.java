package com.quakecheck.backend.service;

import com.quakecheck.backend.domain.*;
import com.quakecheck.backend.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

@Service
@RequiredArgsConstructor
public class SapZipParseService {

    private final AnalysisRepository analysisRepository;
    private final AnalysisStoryDriftRepository driftRepo;
    private final AnalysisModalMassRepository modalRepo;
    private final AnalysisBaseShearRepository baseShearRepo;
    private final AnalysisTorsionRepository torsionRepo;

    @Transactional
    public void parse(UUID analysisId) {
        Analysis analysis = analysisRepository.findById(analysisId)
                .orElseThrow(() -> new IllegalArgumentException("Analysis not found"));

        driftRepo.deleteAllByAnalysis_Id(analysisId);
        modalRepo.deleteAllByAnalysis_Id(analysisId);
        baseShearRepo.deleteAllByAnalysis_Id(analysisId);
        torsionRepo.deleteAllByAnalysis_Id(analysisId);

        File zip = new File(analysis.getStoragePath());
        if (!zip.exists()) {
            throw new IllegalStateException("Zip not found on disk: " + zip);
        }

        try (ZipFile zf = new ZipFile(zip)) {
            parseStoryDrifts(zf, analysis);
            parseModalMass(zf, analysis);
            parseBaseShear(zf, analysis);
            parseTorsion(zf, analysis);
        } catch (IOException e) {
            throw new RuntimeException("Zip parse failed", e);
        }
    }

    private void parseStoryDrifts(ZipFile zf, Analysis analysis) throws IOException {
        ZipEntry entry = zf.getEntry("story_drifts.csv");
        if (entry == null) return;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(zf.getInputStream(entry), StandardCharsets.UTF_8))) {

            String header = br.readLine(); // Story,Combo,DriftRatio
            if (header == null) return;

            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;

                String[] p = line.split(",", -1);
                if (p.length < 3) continue;

                driftRepo.save(AnalysisStoryDrift.builder()
                        .id(UUID.randomUUID())
                        .analysis(analysis)
                        .story(p[0].trim())
                        .combo(p[1].trim())
                        .driftRatio(new BigDecimal(p[2].trim()))
                        .build());
            }
        }
    }

    private void parseModalMass(ZipFile zf, Analysis analysis) throws IOException {
        ZipEntry entry = zf.getEntry("modal_mass.csv");
        if (entry == null) return;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(zf.getInputStream(entry), StandardCharsets.UTF_8))) {

            String header = br.readLine(); // Mode,PeriodSec,Ux,Uy
            if (header == null) return;

            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;

                String[] p = line.split(",", -1);
                if (p.length < 4) continue;

                modalRepo.save(AnalysisModalMass.builder()
                        .id(UUID.randomUUID())
                        .analysis(analysis)
                        .mode(Integer.parseInt(p[0].trim()))
                        .periodSec(new BigDecimal(p[1].trim()))
                        .ux(new BigDecimal(p[2].trim()))
                        .uy(new BigDecimal(p[3].trim()))
                        .build());
            }
        }
    }

    private void parseBaseShear(ZipFile zf, Analysis analysis) throws IOException {
        ZipEntry entry = zf.getEntry("base_shear.csv");
        if (entry == null) return;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(zf.getInputStream(entry), StandardCharsets.UTF_8))) {

            String header = br.readLine(); // LoadCase,BaseShear_kN,ScaleFactor
            if (header == null) return;

            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;

                String[] p = line.split(",", -1);
                if (p.length < 3) continue;

                baseShearRepo.save(AnalysisBaseShear.builder()
                        .id(UUID.randomUUID())
                        .analysis(analysis)
                        .loadCase(p[0].trim())
                        .baseShearKn(new BigDecimal(p[1].trim()))
                        .scaleFactor(new BigDecimal(p[2].trim()))
                        .build());
            }
        }
    }

    private void parseTorsion(ZipFile zf, Analysis analysis) throws IOException {
        ZipEntry entry = zf.getEntry("torsion.csv");
        if (entry == null) return;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(zf.getInputStream(entry), StandardCharsets.UTF_8))) {

            String header = br.readLine(); // Story,Direction,DeltaMax,DeltaAvg
            if (header == null) return;

            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;

                String[] p = line.split(",", -1);
                if (p.length < 4) continue;

                BigDecimal deltaMax = new BigDecimal(p[2].trim());
                BigDecimal deltaAvg = new BigDecimal(p[3].trim());

                if (deltaAvg.compareTo(BigDecimal.ZERO) == 0) {
                    continue;
                }

                BigDecimal etaBi = deltaMax.divide(deltaAvg, 6, java.math.RoundingMode.HALF_UP);

                torsionRepo.save(AnalysisTorsion.builder()
                        .id(UUID.randomUUID())
                        .analysis(analysis)
                        .story(p[0].trim())
                        .direction(p[1].trim())
                        .deltaMax(deltaMax)
                        .deltaAvg(deltaAvg)
                        .etaBi(etaBi)
                        .build());
            }
        }
    }
}