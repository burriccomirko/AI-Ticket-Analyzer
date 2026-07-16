package com.burriccomirko.aiticketanalyzer.service;

import com.burriccomirko.aiticketanalyzer.dto.TicketAnalysisResponse;
import org.springframework.stereotype.Service;

@Service
public class TicketAnalysisService {

    public TicketAnalysisResponse analyze(String customerMessage) {

        String message = customerMessage.toLowerCase();

        if (message.contains("charged")
                || message.contains("refund")
                || message.contains("payment")
                || message.contains("invoice")) {

            return new TicketAnalysisResponse(
                    "BILLING",
                    "HIGH",
                    "Customer reports a billing or payment issue.",
                    "Verify the transaction and contact the customer.",
                    true
            );
        }

        if (message.contains("login")
                || message.contains("password")
                || message.contains("error")
                || message.contains("not working")) {

            return new TicketAnalysisResponse(
                    "TECHNICAL",
                    "HIGH",
                    "Customer reports a technical issue.",
                    "Investigate the account or application error.",
                    false
            );
        }

        if (message.contains("price")
                || message.contains("demo")
                || message.contains("buy")
                || message.contains("services")) {

            return new TicketAnalysisResponse(
                    "SALES",
                    "MEDIUM",
                    "Customer is interested in the product or service.",
                    "Assign the request to the sales team.",
                    false
            );
        }

        if (message.contains("cancel")
                || message.contains("close my account")
                || message.contains("terminate")
                || message.contains("subscription")) {

            return new TicketAnalysisResponse(
                    "CANCELLATION",
                    "HIGH",
                    "Customer wants to cancel a service or subscription.",
                    "Review the account and contact the customer before cancellation.",
                    true
            );
        }

        return new TicketAnalysisResponse(
                "OTHER",
                "MEDIUM",
                "Customer request requires further analysis.",
                "Review the request manually.",
                true
        );
    }
}