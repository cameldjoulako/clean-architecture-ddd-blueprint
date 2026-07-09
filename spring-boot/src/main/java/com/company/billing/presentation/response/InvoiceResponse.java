package com.company.billing.presentation.response;

import com.company.billing.application.dto.InvoiceDTO;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceResponse(String id, String clientName, BigDecimal amount, String currency,
                               LocalDate issuedAt, String status) {

    public static InvoiceResponse fromDTO(InvoiceDTO dto) {
        return new InvoiceResponse(dto.id(), dto.clientName(), dto.amount(), dto.currency(), dto.issuedAt(), dto.status());
    }
}
