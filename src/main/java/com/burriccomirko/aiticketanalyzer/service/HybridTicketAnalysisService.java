package com.burriccomirko.aiticketanalyzer.service;

import com.burriccomirko.aiticketanalyzer.dto.TicketAnalysisResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class HybridTicketAnalysisService {

    private static final Logger log =
            LoggerFactory.getLogger(HybridTicketAnalysisService.class);

    private final GeminiTicketAnalysisService geminiService;
    private final TicketAnalysisService baselineService;

    public HybridTicketAnalysisService(
            GeminiTicketAnalysisService geminiService,
            TicketAnalysisService baselineService
    ) {
        this.geminiService = geminiService;
        this.baselineService = baselineService;
    }

    public TicketAnalysisResponse analyze(String customerMessage) {

        try {
            return geminiService.analyze(customerMessage);

        } catch (RuntimeException exception) {

            log.warn(
                    "Gemini failed. Using deterministic baseline fallback."
            );

            return baselineService.analyze(customerMessage);
        }
    }
}