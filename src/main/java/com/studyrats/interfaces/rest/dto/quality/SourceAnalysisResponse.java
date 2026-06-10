package com.studyrats.interfaces.rest.dto.quality;

public record SourceAnalysisResponse(
        String fileName,
        int sourceFiles,
        int linesOfCode,
        double averageCyclomaticComplexity,
        int detectedDefectSignals
) {
}

