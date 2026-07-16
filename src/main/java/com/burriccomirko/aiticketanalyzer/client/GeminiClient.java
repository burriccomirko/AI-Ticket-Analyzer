package com.burriccomirko.aiticketanalyzer.client;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.net.http.HttpTimeoutException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class GeminiClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String apiUrl;
    private final String model;

    public GeminiClient(
            ObjectMapper objectMapper,
            @Value("${gemini.api.key}") String apiKey,
            @Value("${gemini.api.url}") String apiUrl,
            @Value("${gemini.model}") String model
    ) {
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.model = model;

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

  public String analyzeTicket(String customerMessage) {

    try {
        ObjectNode requestBody =
                createRequestBody(customerMessage);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .timeout(Duration.ofSeconds(90))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(
                        objectMapper.writeValueAsString(requestBody)
                ))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200
                || response.statusCode() >= 300) {

            throw new IllegalStateException(
                    "Gemini API error "
                            + response.statusCode()
                            + ": "
                            + response.body()
            );
        }

        return extractModelOutput(response.body());

    } catch (HttpTimeoutException exception) {
        throw new IllegalStateException(
                "Gemini request timed out after 90 seconds",
                exception
        );

    } catch (InterruptedException exception) {
        Thread.currentThread().interrupt();

        throw new IllegalStateException(
                "Gemini request was interrupted",
                exception
        );

    } catch (IOException exception) {
        throw new IllegalStateException(
                "Gemini network error: "
                        + exception.getClass().getSimpleName()
                        + " - "
                        + exception.getMessage(),
                exception
        );
    }
}

    private ObjectNode createRequestBody(String customerMessage) {

        ObjectNode body = objectMapper.createObjectNode();

        body.put("model", model);
        body.put("store", false);

        body.put(
                "system_instruction",
                """
                You analyze customer-support tickets.

                Classify each ticket using exactly one category:
                BILLING, TECHNICAL, SALES, CANCELLATION, OTHER.

                Priority must be exactly:
                LOW, MEDIUM, HIGH.

                Set humanReviewRequired to true for:
                refunds, payments, cancellations, uncertain cases
                or potentially sensitive actions.

                Do not invent information.
                """
        );

        body.put(
                "input",
                "Analyze this customer ticket:\n" + customerMessage
        );

        ObjectNode generationConfig =
                body.putObject("generation_config");

        generationConfig.put("temperature", 0.1);
        generationConfig.put("thinking_level", "low");

        ObjectNode responseFormat =
                body.putObject("response_format");

        responseFormat.put("type", "text");
        responseFormat.put("mime_type", "application/json");

        ObjectNode schema = responseFormat.putObject("schema");
        schema.put("type", "object");
        schema.put("additionalProperties", false);

        ObjectNode properties = schema.putObject("properties");

        ObjectNode category = properties.putObject("category");
        category.put("type", "string");
        category.putArray("enum")
                .add("BILLING")
                .add("TECHNICAL")
                .add("SALES")
                .add("CANCELLATION")
                .add("OTHER");

        ObjectNode priority = properties.putObject("priority");
        priority.put("type", "string");
        priority.putArray("enum")
                .add("LOW")
                .add("MEDIUM")
                .add("HIGH");

        properties.putObject("summary")
                .put("type", "string");

        properties.putObject("suggestedAction")
                .put("type", "string");

        properties.putObject("humanReviewRequired")
                .put("type", "boolean");

        schema.putArray("required")
                .add("category")
                .add("priority")
                .add("summary")
                .add("suggestedAction")
                .add("humanReviewRequired");

        return body;
    }

    private String extractModelOutput(String responseBody)
            throws IOException {

        JsonNode root = objectMapper.readTree(responseBody);

        for (JsonNode step : root.path("steps")) {

            if (!"model_output".equals(step.path("type").asText())) {
                continue;
            }

            for (JsonNode content : step.path("content")) {

                if ("text".equals(content.path("type").asText())) {
                    String text = content.path("text").asText();

                    if (!text.isBlank()) {
                        return text;
                    }
                }
            }
        }

        throw new IllegalStateException(
                "Gemini returned no usable model output"
        );
    }
}