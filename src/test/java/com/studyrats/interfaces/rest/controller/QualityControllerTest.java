package com.studyrats.interfaces.rest.controller;

import com.studyrats.application.service.QualityMetricsService;
import com.studyrats.interfaces.rest.dto.quality.CoverageBreakdownResponse;
import com.studyrats.interfaces.rest.dto.quality.QualityMetricsResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class QualityControllerTest {

    private final QualityMetricsService service = mock(QualityMetricsService.class);
    private final QualityController controller = new QualityController(service);

    @Test
    void getMetrics_ShouldReturnServiceResponse() {
        QualityMetricsResponse metrics = metrics();
        when(service.readCurrentMetrics()).thenReturn(metrics);

        ResponseEntity<QualityMetricsResponse> response = controller.getMetrics();

        assertEquals(200, response.getStatusCode().value());
        assertSame(metrics, response.getBody());
        verify(service).readCurrentMetrics();
    }

    @Test
    void runTests_ShouldReturnServiceResponse() {
        QualityMetricsResponse metrics = metrics();
        when(service.runTestsAndCoverage()).thenReturn(metrics);

        ResponseEntity<QualityMetricsResponse> response = controller.runTests();

        assertEquals(200, response.getStatusCode().value());
        assertSame(metrics, response.getBody());
        verify(service).runTestsAndCoverage();
    }

    @Test
    void analyzeSource_ShouldForwardUploadedFileToService() {
        QualityMetricsResponse metrics = metrics();
        MockMultipartFile file = new MockMultipartFile("file", "code.ts", "text/typescript", "const ok = true;".getBytes());
        when(service.analyzeSource(file)).thenReturn(metrics);

        ResponseEntity<QualityMetricsResponse> response = controller.analyzeSource(file);

        assertEquals(200, response.getStatusCode().value());
        assertSame(metrics, response.getBody());
        verify(service).analyzeSource(file);
    }

    private QualityMetricsResponse metrics() {
        return new QualityMetricsResponse(
                80,
                10,
                10,
                0,
                "1.0s",
                0,
                0,
                2.0,
                "CI/CD configurado e testes aprovados",
                "Alta aderencia medida",
                "Processo padronizado e controlado",
                new CoverageBreakdownResponse(80, 75, 90, 85),
                null,
                "ok"
        );
    }
}

