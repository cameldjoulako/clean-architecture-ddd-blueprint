package com.company.billing.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Domain Event : fait partie du langage metier. Publie quand une facture est creee,
 * pour permettre a d'autres bounded contexts (ex: Notification) de reagir sans
 * couplage direct.
 */
public record InvoiceCreatedEvent(UUID invoiceId, String clientName, BigDecimal amount) {
}
