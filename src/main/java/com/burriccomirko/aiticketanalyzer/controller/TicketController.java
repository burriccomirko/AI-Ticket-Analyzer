package com.burriccomirko.aiticketanalyzer.controller;

import com.burriccomirko.aiticketanalyzer.dto.TicketAnalysisResponse;
import com.burriccomirko.aiticketanalyzer.dto.TicketRequest;
import com.burriccomirko.aiticketanalyzer.service.GeminiTicketAnalysisService;
import com.burriccomirko.aiticketanalyzer.service.HybridTicketAnalysisService;
import com.burriccomirko.aiticketanalyzer.service.TicketAnalysisService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketAnalysisService baselineService;
    private final GeminiTicketAnalysisService geminiService;
    private final HybridTicketAnalysisService hybridService;

    public TicketController(
            TicketAnalysisService baselineService,
            GeminiTicketAnalysisService geminiService,
            HybridTicketAnalysisService hybridService
    ) {
        this.baselineService = baselineService;
        this.geminiService = geminiService;
        this.hybridService = hybridService;
    }

    @PostMapping("/analyze")
    public TicketAnalysisResponse analyzeWithBaseline(
            @Valid @RequestBody TicketRequest request
    ) {
        return baselineService.analyze(
                request.customerMessage()
        );
    }

    @PostMapping("/analyze-ai")
    public TicketAnalysisResponse analyzeWithAi(
            @Valid @RequestBody TicketRequest request
    ) {
        return geminiService.analyze(
                request.customerMessage()
        );
    }

    @PostMapping("/analyze-hybrid")
    public TicketAnalysisResponse analyzeWithHybrid(
            @Valid @RequestBody TicketRequest request
    ) {
        return hybridService.analyze(
                request.customerMessage()
        );
    }
}