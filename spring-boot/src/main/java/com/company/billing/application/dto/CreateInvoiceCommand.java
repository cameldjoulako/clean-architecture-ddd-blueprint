package com.company.billing.application.dto;

import java.math.BigDecimal;

/**
 * DTO d'entree de l'Application. Different d'un Request web : celui-ci ne connait
 * rien du HTTP, il peut aussi bien etre construit depuis un CLI, un consumer Kafka
 * ou un test unitaire.
 */
public record CreateInvoiceCommand(String clientName, BigDecimal amount, String currency) {
}
