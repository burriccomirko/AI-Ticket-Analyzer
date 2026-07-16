package com.burriccomirko.aiticketanalyzer.service;

import com.burriccomirko.aiticketanalyzer.dto.TicketAnalysisResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@EnabledIfEnvironmentVariable(
        named = "GEMINI_API_KEY",
        matches = ".+"
)
class GeminiEvaluationIT {

    @Autowired
    private GeminiTicketAnalysisService service;

    @Test
    void evaluateGeminiAccuracy() throws Exception {

        Path datasetPath = Path.of(
                "src/test/resources/evaluation-dataset.csv"
        );

        List<String> lines = Files.readAllLines(datasetPath);

        int totalCases = 0;
        int successfulCalls = 0;
        int correctCategories = 0;
        int correctPriorities = 0;
        int correctHumanReviews = 0;

        for (String line : lines.subList(1, lines.size())) {

            String[] values = line.split(",", 4);

            String message = values[0].trim();
            String expectedCategory = values[1].trim();
            String expectedPriority = values[2].trim();
            boolean expectedHumanReview =
                    Boolean.parseBoolean(values[3].trim());

            totalCases++;

            try {
                TicketAnalysisResponse result =
                        service.analyze(message);

                successfulCalls++;

                if (expectedCategory.equalsIgnoreCase(
                        result.category())) {
                    correctCategories++;
                }

                if (expectedPriority.equalsIgnoreCase(
                        result.priority())) {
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
                                + "\nExpected priority: "
                                + expectedPriority
                                + "\nActual priority: "
                                + result.priority()
                                + "\nExpected human review: "
                                + expectedHumanReview
                                + "\nActual human review: "
                                + result.humanReviewRequired()
                );

            } catch (Exception exception) {

                System.out.println(
                        "\nMessage: " + message
                                + "\nGemini call failed: "
                                + exception.getMessage()
                );
            }

            // Piccola pausa per ridurre il rischio di rate limiting
            Thread.sleep(1000);
        }

        double apiSuccessRate =
                successfulCalls * 100.0 / totalCases;

        double categoryAccuracy =
        successfulCalls == 0
                ? 0
                : correctCategories * 100.0 / successfulCalls;

double priorityAccuracy =
        successfulCalls == 0
                ? 0
                : correctPriorities * 100.0 / successfulCalls;

double humanReviewAccuracy =
        successfulCalls == 0
                ? 0
                : correctHumanReviews * 100.0 / successfulCalls;

        System.out.println("\n--- GEMINI EVALUATION ---");
        System.out.println(
                "API success rate: "
                        + apiSuccessRate + "%"
        );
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

        assertTrue(
                successfulCalls > 0,
                "Gemini did not return any successful response"
        );
    }
}