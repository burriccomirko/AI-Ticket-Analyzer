# AI Ticket Analyzer

A Spring Boot application that classifies customer-support tickets using three approaches:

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
```

Example response:

```json
{
  "category": "BILLING",
  "priority": "HIGH",
  "summary": "Customer reports an unrecognized transaction on their account.",
  "suggestedAction": "Investigate the transaction history and verify whether the transaction was authorized.",
  "humanReviewRequired": true
}
```

---

## Architecture

```text
Client
  |
  v
TicketController
  |
  +-- POST /api/tickets/analyze
  |       |
  |       v
  |   TicketAnalysisService
  |   Deterministic keyword rules
  |
  +-- POST /api/tickets/analyze-ai
  |       |
  |       v
  |   GeminiTicketAnalysisService
  |       |
  |       v
  |   GeminiClient
  |       |
  |       v
  |   Gemini API
  |
  +-- POST /api/tickets/analyze-hybrid
          |
          v
      HybridTicketAnalysisService
          |
          +-- Gemini succeeds
          |       |
          |       v
          |   Return AI response
          |
          +-- Gemini fails or times out
                  |
                  v
              Return baseline response
```

---

## Technology Stack

- Java 21
- Spring Boot
- Spring Web
- Jakarta Validation
- Java HTTP Client
- Gemini API
- Jackson
- JUnit 5
- Mockito
- Maven
- H2 Database
- Spring Data JPA

---

## Ticket Categories

The classifier returns exactly one of the following categories:

- `BILLING`
- `TECHNICAL`
- `SALES`
- `CANCELLATION`
- `OTHER`

Priority values are restricted to:

- `LOW`
- `MEDIUM`
- `HIGH`

---

## API Endpoints

### Deterministic baseline

```http
POST /api/tickets/analyze
```

Uses keyword-based deterministic rules.

PowerShell example:

```powershell
Invoke-RestMethod `
  -Uri "http://localhost:8080/api/tickets/analyze" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"customerMessage":"I want to cancel my subscription."}'
```

---

### Gemini analysis

```http
POST /api/tickets/analyze-ai
```

Sends the ticket to Gemini and returns a structured response.

PowerShell example:

```powershell
Invoke-RestMethod `
  -Uri "http://localhost:8080/api/tickets/analyze-ai" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"customerMessage":"I was charged twice and need a refund."}'
```

---

### Hybrid analysis

```http
POST /api/tickets/analyze-hybrid
```

Uses Gemini when available.

If the Gemini request fails, times out, or returns an unusable result, the deterministic baseline is used automatically.

PowerShell example:

```powershell
Invoke-RestMethod `
  -Uri "http://localhost:8080/api/tickets/analyze-hybrid" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"customerMessage":"There is a transaction on my account that I do not recognize."}'
```

The hybrid endpoint combines semantic AI classification with deterministic reliability.

---

## Configuration

The Gemini API key must never be committed to the repository.

The application reads it from the following environment variable:

```text
GEMINI_API_KEY
```

Set it in PowerShell:

```powershell
$env:GEMINI_API_KEY="YOUR_API_KEY"
```

The main configuration is stored in:

```text
src/main/resources/application.properties
```

Example configuration:

```properties
spring.application.name=ai-ticket-analyzer

gemini.api.key=${GEMINI_API_KEY}
gemini.api.url=https://generativelanguage.googleapis.com/v1beta/interactions
gemini.model=gemini-3.5-flash
```

---

## Running the Application

### Prerequisites

- Java 21
- A Gemini API key
- Internet access for the AI endpoints

From the project directory, run:

```powershell
.\mvnw.cmd spring-boot:run
```

The application starts on:

```text
http://localhost:8080
```

---

## Automated Tests

Run the normal test suite with:

```powershell
.\mvnw.cmd test
```

Latest normal test result:

```text
Tests run: 9
Failures: 0
Errors: 0
BUILD SUCCESS
```

The normal test suite includes:

- Application-context test
- Rule-based classification tests
- Baseline evaluation test
- Hybrid-service success-path test
- Hybrid-service fallback test
- Gemini-service tests using Mockito

The normal test suite does not make real Gemini API calls.

---

## AI Integration Evaluation

The real Gemini evaluation is intentionally separated from the normal unit-test suite because it:

- Makes external API calls
- Can consume API quota
- May take several minutes
- Is affected by network latency
- Is affected by external-service availability

Run it manually with:

```powershell
.\mvnw.cmd -Dtest=GeminiEvaluationIT test
```

The evaluation dataset is stored in:

```text
src/test/resources/evaluation-dataset.csv
```

---

## Evaluation Results

The initial development dataset contains five representative support tickets.

This is a small engineering evaluation dataset, not a statistically significant production benchmark.

### Deterministic baseline

| Metric | Result |
|---|---:|
| Category accuracy | 80% |
| Priority accuracy | 80% |
| Human-review accuracy | 100% |

The baseline failed on the following example:

```text
There is a transaction on my account that I do not recognize.
```

The sentence did not contain one of the predefined billing keywords, so the baseline returned:

```text
OTHER
```

Gemini understood the semantic meaning and returned:

```text
Category: BILLING
Priority: HIGH
Human review required: true
```

### Gemini observations

One evaluation run produced:

| Metric | Result |
|---|---:|
| API success rate | 60% |
| Category accuracy on successful calls | 100% |
| Priority accuracy on successful calls | 66.7% |
| Human-review accuracy on successful calls | 100% |

A later evaluation run experienced zero successful external calls because of API or network instability.

This highlighted an important distinction:

```text
Model quality is not the same as system reliability.
```

The model performed well when a valid response was received, but external calls introduced latency and availability risk.

That finding motivated the hybrid fallback architecture.

---

## Reliability and Guardrails

The project includes several reliability controls:

- Input validation
- Strict output schema
- Restricted category values
- Restricted priority values
- Human-review flag for sensitive actions
- HTTP connection timeout
- HTTP request timeout
- JSON parsing
- Error handling
- Deterministic fallback
- Tests for both AI success and AI failure paths

The hybrid flow is:

```text
Try Gemini
    |
    +-- Success
    |      |
    |      v
    |   Return structured AI response
    |
    +-- Failure
           |
           v
       Log the failure
           |
           v
       Run deterministic baseline
           |
           v
       Return baseline response
```

This ensures that an external AI-service failure does not make the entire ticket-analysis endpoint unavailable.

---

## Key Engineering Lessons

### 1. A baseline is necessary

Without a deterministic baseline, there is no meaningful way to measure whether the AI solution improves the system.

### 2. Semantic understanding improves coverage

Keyword rules work for known wording but can fail when customers express the same intent using different language.

### 3. Accuracy alone is insufficient

An AI model may produce high-quality responses while still introducing:

- Timeout risk
- API failures
- Variable latency
- External dependencies
- Usage costs

### 4. Non-deterministic systems need deterministic controls

The AI model is used for semantic reasoning, while traditional software controls:

- API contracts
- Validation
- Timeouts
- Error handling
- Fallback behavior
- Testing

### 5. Human review remains important

Refunds, payments, cancellations, unauthorized transactions, and uncertain cases are flagged for human review rather than being fully automated.

---

## Project Structure

```text
src
|-- main
|   |-- java
|   |   `-- com.burriccomirko.aiticketanalyzer
|   |       |-- client
|   |       |   `-- GeminiClient.java
|   |       |-- controller
|   |       |   |-- HealthController.java
|   |       |   `-- TicketController.java
|   |       |-- dto
|   |       |   |-- TicketRequest.java
|   |       |   `-- TicketAnalysisResponse.java
|   |       `-- service
|   |           |-- TicketAnalysisService.java
|   |           |-- GeminiTicketAnalysisService.java
|   |           `-- HybridTicketAnalysisService.java
|   `-- resources
|       `-- application.properties
|
`-- test
    |-- java
    |   `-- com.burriccomirko.aiticketanalyzer
    |       |-- AiTicketAnalyzerApplicationTests.java
    |       `-- service
    |           |-- TicketAnalysisServiceTest.java
    |           |-- BaselineEvaluationTest.java
    |           |-- HybridTicketAnalysisServiceTest.java
    |           `-- GeminiEvaluationIT.java
    `-- resources
        `-- evaluation-dataset.csv
```

---

## Main Components

### `TicketController`

Exposes the REST endpoints and delegates ticket analysis to the appropriate service.

### `TicketAnalysisService`

Implements the deterministic keyword-based baseline.

### `GeminiTicketAnalysisService`

Calls the Gemini client and converts the returned JSON into a structured Java response.

### `GeminiClient`

Builds the HTTP request, sends it to Gemini, extracts the model output, and handles network or timeout errors.

### `HybridTicketAnalysisService`

Attempts Gemini analysis first and falls back to the deterministic service when the AI integration fails.

### `TicketRequest`

Represents the incoming request and validates that the customer message is not blank.

### `TicketAnalysisResponse`

Defines the common structured response returned by every analysis approach.

---

## Security

Secrets must not be stored directly in source code.

The following value is safe to commit:

```properties
gemini.api.key=${GEMINI_API_KEY}
```

A real API key must never be added to:

- `application.properties`
- Java source files
- The README
- Git commits
- Screenshots
- Shared logs

Exposed API keys should be revoked and replaced immediately.

---

## Limitations

The current project is an engineering MVP and not a complete production system.

Current limitations include:

- Small evaluation dataset
- No authentication
- No request rate limiting
- No retry mechanism
- No circuit breaker
- No persistent ticket history
- No latency or cost dashboard
- No prompt versioning
- No confidence score
- No explicit response-source field

---

## Future Improvements

Potential next steps include:

- Add retry logic with exponential backoff
- Add circuit-breaker logic
- Record latency for every Gemini call
- Track whether a response came from Gemini or the fallback
- Expand the evaluation dataset
- Add multilingual ticket examples
- Persist ticket analyses and feedback
- Add rate-limit handling
- Add Docker support
- Add OpenAPI and Swagger documentation
- Add authentication
- Add structured logging and monitoring
- Measure the cost per request
- Add a feedback loop for model evaluation

---

## Interview Explanation

> I built a Spring Boot customer-ticket classifier with a deterministic baseline, a Gemini-powered semantic classifier, and a hybrid fallback layer.
>
> I first created a rule-based baseline and measured it on a small evaluation dataset. The baseline achieved 80% category accuracy but failed on semantically clear messages that did not contain its predefined keywords.
>
> Gemini handled those semantic cases better, but the evaluation also exposed variable latency and API reliability. Instead of treating the model as a fully reliable dependency, I added a deterministic fallback and tested both the success and failure paths.
>
> The main lesson was that deploying AI is not only about model accuracy. It also requires evaluation, guardrails, error handling, observability, and a reliable application layer around the model.

---

## Author

**Mirko Burricco**

