package com.burriccomirko.aiticketanalyzer.dto;

import jakarta.validation.constraints.NotBlank;

public record TicketRequest(

    @NotBlank(message = "Customer message cannot be empty")
    String customerMessage

) {
}