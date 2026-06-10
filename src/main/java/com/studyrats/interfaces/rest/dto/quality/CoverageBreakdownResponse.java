package com.studyrats.interfaces.rest.dto.quality;

public record CoverageBreakdownResponse(
        double statements,
        double branches,
        double functions,
        double lines
) {
}

