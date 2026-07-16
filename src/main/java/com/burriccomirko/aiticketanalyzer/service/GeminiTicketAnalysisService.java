package com.burriccomirko.aiticketanalyzer.service;

import com.burriccomirko.aiticketanalyzer.client.GeminiClient;
import com.burriccomirko.aiticketanalyzer.dto.TicketAnalysisResponse;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

@Service
public class GeminiTicketAnalysisService {

    private final GeminiClient geminiClient;
    private final ObjectMapper objectMapper;

    public GeminiTicketAnalysisService(
            GeminiClient geminiClient,
            ObjectMapper objectMapper
    ) {
        this.geminiClient = geminiClient;
        this.objectMapper = objectMapper;
    }

    public TicketAnalysisResponse analyze(String customerMessage) {

        String jsonResponse =
                geminiClient.analyzeTicket(customerMessage);

        try {
            return objectMapper.readValue(
                    jsonResponse,
                    TicketAnalysisResponse.class
            );

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Gemini returned invalid ticket analysis JSON",
                    exception
            );
        }
    }
}