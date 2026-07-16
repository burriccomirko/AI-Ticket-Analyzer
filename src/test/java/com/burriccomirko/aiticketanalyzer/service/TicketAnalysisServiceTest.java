package com.burriccomirko.aiticketanalyzer.service;

import com.burriccomirko.aiticketanalyzer.dto.TicketAnalysisResponse;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TicketAnalysisServiceTest {

    private final TicketAnalysisService service =
            new TicketAnalysisService();

    @ParameterizedTest
    @CsvSource({
            "'I was charged twice and need a refund', BILLING, HIGH, true",
            "'I cannot login because my password gives an error', TECHNICAL, HIGH, false",
            "'I would like a demo and information about your prices', SALES, MEDIUM, false",
            "'I want to cancel my subscription', CANCELLATION, HIGH, true",
            "'Could somebody contact me tomorrow?', OTHER, MEDIUM, true"
    })
    void shouldClassifyCustomerTickets(
            String customerMessage,
            String expectedCategory,
            String expectedPriority,
            boolean expectedHumanReview
    ) {

        TicketAnalysisResponse result =
                service.analyze(customerMessage);

        assertEquals(expectedCategory, result.category());
        assertEquals(expectedPriority, result.priority());
        assertEquals(
                expectedHumanReview,
                result.humanReviewRequired()
        );
    }
}