package com.company.billing.domain.exception;

import java.util.UUID;

public class InvoiceNotFoundException extends RuntimeException {
    public InvoiceNotFoundException(UUID invoiceId) {
        super("Facture introuvable : " + invoiceId);
    }
}
