package com.burriccomirko.aiticketanalyzer.service;

import com.burriccomirko.aiticketanalyzer.dto.TicketAnalysisResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HybridTicketAnalysisServiceTest {

    @Mock
    private GeminiTicketAnalysisService geminiService;

    @Mock
    private TicketAnalysisService baselineService;

    @InjectMocks
    private HybridTicketAnalysisService hybridService;

    @Test
    void returnsGeminiResponseWhenGeminiWorks() {

        String message = "Unrecognized transaction";

        TicketAnalysisResponse geminiResponse =
                new TicketAnalysisResponse(
                        "BILLING",
                        "HIGH",
                        "Unrecognized transaction",
                        "Investigate transaction",
                        true
                );

        when(geminiService.analyze(message))
                .thenReturn(geminiResponse);

        TicketAnalysisResponse result =
                hybridService.analyze(message);

        assertEquals("BILLING", result.category());

        verify(geminiService).analyze(message);
        verifyNoInteractions(baselineService);
    }

    @Test
    void usesBaselineWhenGeminiFails() {

        String message = "I want to cancel my subscription";

        TicketAnalysisResponse baselineResponse =
                new TicketAnalysisResponse(
                        "CANCELLATION",
                        "HIGH",
                        "Cancellation request",
                        "Contact retention team",
                        true
                );

        when(geminiService.analyze(message))
                .thenThrow(new IllegalStateException("Gemini timeout"));

        when(baselineService.analyze(message))
                .thenReturn(baselineResponse);

        TicketAnalysisResponse result =
                hybridService.analyze(message);

        assertEquals("CANCELLATION", result.category());

        verify(geminiService).analyze(message);
        verify(baselineService).analyze(message);
    }
}