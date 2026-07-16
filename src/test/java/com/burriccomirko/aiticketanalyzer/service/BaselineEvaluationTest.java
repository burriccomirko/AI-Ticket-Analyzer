package com.burriccomirko.aiticketanalyzer.service;

import com.burriccomirko.aiticketanalyzer.dto.TicketAnalysisResponse;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BaselineEvaluationTest {

    private final TicketAnalysisService service =
            new TicketAnalysisService();

    @Test
    void evaluateBaselineAccuracy() throws IOException {

        Path datasetPath = Path.of(
                "src/test/resources/evaluation-dataset.csv"
        );

        List<String> lines = Files.readAllLines(datasetPath);

        int totalCases = 0;
        int correctCategories = 0;
        int correctPriorities = 0;
        int correctHumanReviews = 0;

        // Saltiamo l'intestazione del CSV
        for (String line : lines.subList(1, lines.size())) {

            String[] values = line.split(",");

            String message = values[0];
            String expectedCategory = values[1];
            String expectedPriority = values[2];
            boolean expectedHumanReview =
                    Boolean.parseBoolean(values[3]);

            TicketAnalysisResponse result =
                    service.analyze(message);

            totalCases++;

            if (expectedCategory.equals(result.category())) {
                correctCategories++;
            }

            if (expectedPriority.equals(result.priority())) {
                correctPriorities++;
            }

            if (expectedHumanReview
                    == result.humanReviewRequired()) {
                correctHumanReviews++;
            }

            System.out.println(
                    "\nMessage: " + message
                            + "\nExpected category: "
                            + expectedCategory
                            + "\nActual category: "
                            + result.category()
            );
        }

        double categoryAccuracy =
                correctCategories * 100.0 / totalCases;

        double priorityAccuracy =
                correctPriorities * 100.0 / totalCases;

        double humanReviewAccuracy =
                correctHumanReviews * 100.0 / totalCases;

        System.out.println("\n--- BASELINE EVALUATION ---");
        System.out.println(
                "Category accuracy: "
                        + categoryAccuracy + "%"
        );
        System.out.println(
                "Priority accuracy: "
                        + priorityAccuracy + "%"
        );
        System.out.println(
                "Human review accuracy: "
                        + humanReviewAccuracy + "%"
        );

        assertTrue(totalCases > 0);
    }
}