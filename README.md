# AI Ticket Analyzer

A Spring Boot application that classifies customer-support tickets using three different approaches:

1. A deterministic rule-based baseline
2. A Gemini-powered AI classifier
3. A hybrid service that uses Gemini first and automatically falls back to the deterministic baseline when the AI call fails

The project demonstrates how to integrate a non-deterministic AI model into a structured backend while maintaining reliability through validation, evaluation, testing, and fallback logic.

---

## Project Goal

The application receives a customer-support message and returns a structured analysis containing:

- Ticket category
- Priority
- Summary
- Suggested action
- Human-review requirement

Example request:

```json
{
  "customerMessage": "There is a transaction on my account that I do not recognize."
}

Example response:

{
  "category": "BILLING",
  "priority": "HIGH",
  "summary": "Customer reports an unrecognized transaction on their account.",
  "suggestedAction": "Investigate the transaction history and verify whether the transaction was authorized.",
  "humanReviewRequired": true
}
Architecture
                         ┌─────────────────────┐
                         │    REST Request     │
                         └──────────┬──────────┘
                                    │
                         ┌──────────▼──────────┐
                         │  TicketController   │
                         └──────────┬──────────┘
                                    │
             ┌──────────────────────┼──────────────────────┐
             │                      │                      │
             ▼                      ▼                      ▼
   ┌──────────────────┐   ┌──────────────────┐   ┌────────────────────┐
   │ Baseline Service │   │  Gemini Service  │   │   Hybrid Service   │
   │                  │   │                  │   │                    │
   │ Keyword rules    │   │ Gemini API call  │   │ Gemini first       │
   │ Deterministic    │   │ Structured JSON  │   │ Baseline fallback  │
   └──────────────────┘   └──────────────────┘   └─────────┬──────────┘
                                                           │
                                  ┌────────────────────────┴──────────────┐
                                  │                                       │
                                  ▼                                       ▼
                       Gemini succeeds                         Gemini fails or times out
                                  │                                       │
                                  ▼                                       ▼
                       Return AI response                       Return baseline response
Technology Stack
-Java 21
-Spring Boot
-Spring Web
-Jakarta Validation
-Java HTTP Client
-Gemini API
-Jackson
-JUnit 5
-Mockito
-Maven
-H2 Database
-Spring Data JPA
-Ticket Categories

The classifier returns exactly one of the following categories:

-BILLING
-TECHNICAL
-SALES
-CANCELLATION
-OTHER

Priority values are restricted to:

-LOW
-MEDIUM
-HIGH
API Endpoints
Deterministic baseline
POST /api/tickets/analyze

Uses keyword-based rules.

PowerShell example:

Invoke-RestMethod `
  -Uri "http://localhost:8080/api/tickets/analyze" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"customerMessage":"I want to cancel my subscription."}'
Gemini analysis
POST /api/tickets/analyze-ai

Sends the ticket to Gemini and returns a structured response.

PowerShell example:

Invoke-RestMethod `
  -Uri "http://localhost:8080/api/tickets/analyze-ai" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"customerMessage":"I was charged twice and need a refund."}'
Hybrid analysis
POST /api/tickets/analyze-hybrid

Uses Gemini when available. If the Gemini request fails, times out, or returns an unusable result, the deterministic baseline is used automatically.

PowerShell example:

Invoke-RestMethod `
  -Uri "http://localhost:8080/api/tickets/analyze-hybrid" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"customerMessage":"There is a transaction on my account that I do not recognize."}'

This is the recommended production-style endpoint because it combines semantic AI classification with deterministic reliability.

Configuration

The Gemini API key must never be committed to the repository.

The application reads it from the environment variable:

GEMINI_API_KEY

PowerShell:

$env:GEMINI_API_KEY="YOUR_API_KEY"

The main configuration is stored in:

src/main/resources/application.properties

Example:

spring.application.name=ai-ticket-analyzer

gemini.api.key=${GEMINI_API_KEY}
gemini.api.url=https://generativelanguage.googleapis.com/v1beta/interactions
gemini.model=gemini-3.5-flash
Running the Application

From the project directory:

.\mvnw.cmd spring-boot:run

The application starts on:

http://localhost:8080
Automated Tests

Run the normal test suite with:

.\mvnw.cmd test

Current test result:

Tests run: 9
Failures: 0
Errors: 0
BUILD SUCCESS

The normal test suite includes:

Application-context test
Rule-based classification tests
Baseline evaluation test
Hybrid-service tests
Gemini-success path test using Mockito
Deterministic-fallback test using Mockito

The normal test suite does not make real Gemini API calls.

AI Integration Evaluation

The real Gemini evaluation is intentionally separated from the normal unit-test suite because it:

Makes external API calls
Can consume API quota
May take several minutes
Is affected by network latency and service availability

Run it manually with:

.\mvnw.cmd -Dtest=GeminiEvaluationIT test

Evaluation dataset:

src/test/resources/evaluation-dataset.csv
Evaluation Results

The initial development dataset contains five representative support tickets.

This is a small engineering evaluation dataset, not a statistically significant production benchmark.

Deterministic baseline
Metric	Result
Category accuracy	80%
Priority accuracy	80%
Human-review accuracy	100%

The baseline failed on the following example:

There is a transaction on my account that I do not recognize.

Because the sentence did not contain one of the predefined billing keywords, the baseline returned:

OTHER

Gemini correctly understood the semantic meaning and returned:

BILLING

with high priority and human review enabled.

Gemini observations

One evaluation run produced:

Metric	Result
API success rate	60%
Category accuracy on successful calls	100%
Priority accuracy on successful calls	66.7%
Human-review accuracy on successful calls	100%

A later run experienced zero successful external calls because of API or network instability.

This highlighted an important distinction:

Model quality is not the same as system reliability.

The model performed well when a valid response was received, but external calls introduced latency and availability risk.

That finding motivated the hybrid fallback architecture.

Reliability and Guardrails

The project includes several reliability controls:

Strict output schema
Restricted category values
Restricted priority values
Low-temperature generation
Human-review flag for sensitive actions
HTTP timeout
JSON parsing and validation
Exception handling
Deterministic fallback
Unit tests for both AI success and AI failure paths

The hybrid flow is:

Try Gemini
    │
    ├── Success → return the structured AI response
    │
    └── Failure → log the failure and use the deterministic baseline

This ensures that an external AI-service failure does not make the entire ticket-analysis endpoint unavailable.

Key Engineering Lessons
1. A baseline is necessary

Without a deterministic baseline, there is no meaningful way to measure whether the AI solution is improving the system.

2. Semantic understanding improves coverage

Keyword rules work for known wording but can fail when customers express the same intent using different language.

3. Accuracy alone is insufficient

An AI model may produce high-quality responses while still introducing:

Timeout risk
API failures
Variable latency
External dependencies
Cost
4. Non-deterministic systems need deterministic controls

The AI model is used for semantic reasoning, while traditional software controls:

API contracts
Validation
Timeouts
Error handling
Fallback behavior
Testing
5. Human review remains important

Refunds, payments, cancellations, unauthorized transactions, and uncertain cases are flagged for human review rather than being fully automated.

Project Structure
src
├── main
│   ├── java
│   │   └── com.burriccomirko.aiticketanalyzer
│   │       ├── client
│   │       │   └── GeminiClient.java
│   │       ├── controller
│   │       │   └── TicketController.java
│   │       ├── dto
│   │       │   ├── TicketRequest.java
│   │       │   └── TicketAnalysisResponse.java
│   │       └── service
│   │           ├── TicketAnalysisService.java
│   │           ├── GeminiTicketAnalysisService.java
│   │           └── HybridTicketAnalysisService.java
│   └── resources
│       └── application.properties
└── test
    ├── java
    │   └── com.burriccomirko.aiticketanalyzer
    │       ├── AiTicketAnalyzerApplicationTests.java
    │       └── service
    │           ├── TicketAnalysisServiceTest.java
    │           ├── BaselineEvaluationTest.java
    │           ├── HybridTicketAnalysisServiceTest.java
    │           └── GeminiEvaluationIT.java
    └── resources
        └── evaluation-dataset.csv
Future Improvements

Potential next steps include:

Add retry logic with exponential backoff
Add latency measurements for every Gemini call
Track whether the response came from Gemini or the fallback
Expand the evaluation dataset
Add multilingual tickets
Persist analyses and evaluation results
Add confidence or uncertainty handling
Add API rate-limit handling
Add circuit-breaker logic
Add Docker support
Add OpenAPI and Swagger documentation
Add monitoring and structured logging
Add cost-per-request measurement
Example Interview Explanation

I built a Spring Boot customer-ticket classifier with a deterministic baseline, a Gemini-powered semantic classifier, and a hybrid fallback layer.

I first created a rule-based baseline and measured it on a small evaluation dataset. The baseline achieved 80% category accuracy but failed on semantically clear messages that did not contain its predefined keywords.

Gemini handled those semantic cases better, but the evaluation also exposed variable latency and API reliability. Instead of treating the model as a fully reliable dependency, I added a deterministic fallback and tested both the success and failure paths.

The main lesson was that deploying AI is not only about model accuracy. It also requires evaluation, guardrails, error handling, observability, and a reliable application layer around the model.

Author

Mirko Burricco

Project created as an applied AI and backend engineering demonstration.