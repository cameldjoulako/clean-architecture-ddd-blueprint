package com.company.billing.presentation.mapper;

import com.company.billing.application.dto.CreateInvoiceCommand;
import com.company.billing.presentation.request.CreateInvoiceRequest;

/**
 * Traduit les DTO web vers les DTO d'Application. Pour un mapping aussi simple,
 * une classe dediee peut sembler superflue, mais elle evite que le controller
 * connaisse la structure interne du Command, et absorbe la complexite si le
 * mapping se complexifie plus tard.
 */
public class InvoiceWebMapper {

    public static CreateInvoiceCommand toCommand(CreateInvoiceRequest request) {
        return new CreateInvoiceCommand(request.clientName(), request.amount(), request.currency());
    }
}
