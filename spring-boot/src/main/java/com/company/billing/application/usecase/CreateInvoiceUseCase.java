package com.company.billing.application.usecase;

import com.company.billing.application.dto.CreateInvoiceCommand;
import com.company.billing.application.dto.InvoiceDTO;
import com.company.billing.domain.model.Invoice;
import com.company.billing.domain.repository.InvoiceRepository;
import com.company.billing.domain.valueobject.Money;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/**
 * Use Case : une seule responsabilite, un seul point d'entree (execute).
 * Ne depend que d'interfaces du Domain (InvoiceRepository), jamais d'une classe
 * concrete d'Infrastructure. C'est cette regle qui rend le Use Case testable
 * unitairement avec un simple mock, sans base de donnees ni contexte Spring.
 */
@Service
public class CreateInvoiceUseCase {

    private final InvoiceRepository invoiceRepository;
    private final ApplicationEventPublisher eventPublisher;

    public CreateInvoiceUseCase(InvoiceRepository invoiceRepository, ApplicationEventPublisher eventPublisher) {
        this.invoiceRepository = invoiceRepository;
        this.eventPublisher = eventPublisher;
    }

    public InvoiceDTO execute(CreateInvoiceCommand command) {
        Invoice invoice = Invoice.create(
                command.clientName(),
                Money.of(command.amount(), command.currency())
        );

        invoiceRepository.save(invoice);
        invoice.pullDomainEvents().forEach(eventPublisher::publishEvent);

        return InvoiceDTO.fromDomain(invoice);
    }
}
