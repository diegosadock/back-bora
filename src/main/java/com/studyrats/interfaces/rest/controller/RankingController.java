package com.studyrats.interfaces.rest.controller;

import com.studyrats.application.dto.RankingDto;
import com.studyrats.application.service.RankingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ranking")
@RequiredArgsConstructor
public class RankingController {

    private final RankingService rankingService;

    @GetMapping("/global")
    public ResponseEntity<List<RankingDto>> getGlobalRanking() {
        List<RankingDto> ranking = rankingService.getGlobalRanking();
        return ResponseEntity.ok(ranking);
    }
}
