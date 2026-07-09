package com.company.billing.application.dto;

import com.company.billing.domain.model.Invoice;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de sortie de l'Application. Sert a ne jamais exposer directement l'entite
 * de Domain en dehors de ses frontieres.
 */
public record InvoiceDTO(String id, String clientName, BigDecimal amount, String currency,
                          LocalDate issuedAt, String status) {

    public static InvoiceDTO fromDomain(Invoice invoice) {
        return new InvoiceDTO(
                invoice.id().value().toString(),
                invoice.clientName(),
                invoice.amount().amount(),
                invoice.amount().currency(),
                invoice.issuedAt(),
                invoice.status().name()
        );
    }
}
