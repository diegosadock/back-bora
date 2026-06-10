package com.studyrats.interfaces.rest.dto.quality;

public record QualityMetricsResponse(
        double coverage,
        int totalTests,
        int passedTests,
        int failedTests,
        String averageExecutionTime,
        int bugsFound,
        double defectRate,
        double averageCyclomaticComplexity,
        String pipelineStatus,
        String iso9126Level,
        String mpsBrLevel,
        CoverageBreakdownResponse coverageBreakdown,
        SourceAnalysisResponse sourceAnalysis,
        String lastExecutionOutput
) {
}

