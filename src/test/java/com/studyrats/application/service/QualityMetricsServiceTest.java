package com.studyrats.application.service;

import com.studyrats.interfaces.rest.dto.quality.QualityMetricsResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QualityMetricsServiceTest {

    @TempDir
    Path backendRoot;

    @TempDir
    Path frontendRoot;

    @Test
    void readCurrentMetrics_ShouldReadSurefireJacocoAndFrontendCoverageReports() throws Exception {
        createSurefireReport(backendRoot, 5, 1, 2.5);
        createJacocoReport(backendRoot);
        createFrontendCoverageReport(frontendRoot);
        createWorkflow(frontendRoot);

        QualityMetricsService service = new QualityMetricsService(backendRoot, frontendRoot);

        QualityMetricsResponse response = service.readCurrentMetrics();

        assertEquals(5, response.totalTests());
        assertEquals(4, response.passedTests());
        assertEquals(1, response.failedTests());
        assertEquals("2.5s", response.averageExecutionTime());
        assertEquals(1, response.bugsFound());
        assertEquals(20.0, response.defectRate());
        assertEquals(77.5, response.coverage());
        assertEquals(75.0, response.coverageBreakdown().statements());
        assertEquals("CI/CD configurado com falhas de teste", response.pipelineStatus());
    }

    @Test
    void analyzeSource_ShouldCalculateRealMetricsForUploadedSourceFile() throws Exception {
        createSurefireReport(backendRoot, 2, 0, 1.0);
        createFrontendCoverageReport(frontendRoot);
        String source = """
                export function check(value: number) {
                  // comment ignored
                  if (value > 10) {
                    return true;
                  }
                  // TODO fix validation path
                  return false;
                }
                """;
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "quality.ts",
                "text/typescript",
                source.getBytes(StandardCharsets.UTF_8)
        );
        QualityMetricsService service = new QualityMetricsService(backendRoot, frontendRoot);

        QualityMetricsResponse response = service.analyzeSource(file);

        assertNotNull(response.sourceAnalysis());
        assertEquals("quality.ts", response.sourceAnalysis().fileName());
        assertEquals(1, response.sourceAnalysis().sourceFiles());
        assertEquals(6, response.sourceAnalysis().linesOfCode());
        assertEquals(2.0, response.sourceAnalysis().averageCyclomaticComplexity());
        assertEquals(1, response.sourceAnalysis().detectedDefectSignals());
        assertEquals(1, response.bugsFound());
    }

    @Test
    void analyzeSource_ShouldReadMultipleSourceFilesFromZip() throws Exception {
        MockMultipartFile zip = new MockMultipartFile(
                "file",
                "fontes.zip",
                "application/zip",
                createZipBytes()
        );
        QualityMetricsService service = new QualityMetricsService(backendRoot, frontendRoot);

        QualityMetricsResponse response = service.analyzeSource(zip);

        assertNotNull(response.sourceAnalysis());
        assertEquals(2, response.sourceAnalysis().sourceFiles());
        assertTrue(response.sourceAnalysis().linesOfCode() >= 2);
        assertTrue(response.sourceAnalysis().averageCyclomaticComplexity() >= 1);
    }

    private void createSurefireReport(Path root, int tests, int failures, double time) throws Exception {
        Path reports = root.resolve("target").resolve("surefire-reports");
        Files.createDirectories(reports);
        String xml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <testsuite name="QualityTest" time="%s" tests="%d" errors="0" skipped="0" failures="%d">
                </testsuite>
                """.formatted(time, tests, failures);
        Files.writeString(reports.resolve("TEST-QualityTest.xml"), xml, StandardCharsets.UTF_8);
    }

    private void createJacocoReport(Path root) throws Exception {
        Path report = root.resolve("target").resolve("site").resolve("jacoco");
        Files.createDirectories(report);
        String xml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <report name="quality">
                  <counter type="INSTRUCTION" missed="20" covered="80"/>
                  <counter type="BRANCH" missed="40" covered="60"/>
                  <counter type="METHOD" missed="10" covered="90"/>
                  <counter type="LINE" missed="30" covered="70"/>
                </report>
                """;
        Files.writeString(report.resolve("jacoco.xml"), xml, StandardCharsets.UTF_8);
    }

    private void createFrontendCoverageReport(Path root) throws Exception {
        Path coverage = root.resolve("coverage");
        Files.createDirectories(coverage);
        String html = """
                <span class="strong">70% </span><span class="quiet">Statements</span>
                <span class="strong">80% </span><span class="quiet">Branches</span>
                <span class="strong">90% </span><span class="quiet">Functions</span>
                <span class="strong">80% </span><span class="quiet">Lines</span>
                """;
        Files.writeString(coverage.resolve("index.html"), html, StandardCharsets.UTF_8);
    }

    private void createWorkflow(Path root) throws Exception {
        Path workflow = root.resolve(".github").resolve("workflows");
        Files.createDirectories(workflow);
        Files.writeString(workflow.resolve("ci.yml"), "name: CI", StandardCharsets.UTF_8);
    }

    private byte[] createZipBytes() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            zip.putNextEntry(new ZipEntry("first.ts"));
            zip.write("if (ok) { return true; }".getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
            zip.putNextEntry(new ZipEntry("nested/Second.java"));
            zip.write("class Second { void run() { for (;;) { break; } } }".getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        return bytes.toByteArray();
    }
}
