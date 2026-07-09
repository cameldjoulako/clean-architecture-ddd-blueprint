package com.company.billing.presentation.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO web. Contient les annotations de validation HTTP (Bean Validation), ce qui
 * n'a rien a faire dans le CreateInvoiceCommand de l'Application, lequel doit
 * rester agnostique du transport.
 */
public record CreateInvoiceRequest(
        @NotBlank(message = "Le nom du client est obligatoire") String clientName,
        @NotNull @DecimalMin(value = "0.0", inclusive = true) BigDecimal amount,
        @NotBlank String currency
) {
}
