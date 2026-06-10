package com.studyrats.interfaces.rest.controller;

import com.studyrats.application.service.QualityMetricsService;
import com.studyrats.interfaces.rest.dto.quality.QualityMetricsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/quality")
@RequiredArgsConstructor
public class QualityController {

    private final QualityMetricsService qualityMetricsService;

    @GetMapping("/metrics")
    public ResponseEntity<QualityMetricsResponse> getMetrics() {
        return ResponseEntity.ok(qualityMetricsService.readCurrentMetrics());
    }

    @PostMapping("/tests/run")
    public ResponseEntity<QualityMetricsResponse> runTests() {
        return ResponseEntity.ok(qualityMetricsService.runTestsAndCoverage());
    }

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<QualityMetricsResponse> analyzeSource(@RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(qualityMetricsService.analyzeSource(file));
    }
}

