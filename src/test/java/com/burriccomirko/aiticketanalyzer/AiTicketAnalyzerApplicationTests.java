package com.burriccomirko.aiticketanalyzer;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "gemini.api.key=test-key",
        "gemini.api.url=https://example.com",
        "gemini.model=test-model"
})
class AiTicketAnalyzerApplicationTests {

    @Test
    void contextLoads() {
    }
}