package com.company.billing.domain.model;

import com.company.billing.domain.valueobject.Money;
import com.company.billing.domain.event.InvoiceCreatedEvent;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Entite de domaine pure. Aucune annotation JPA ici : cette classe ne connait rien
 * de la persistance. C'est un objet metier avec une identite (invoiceId) et un
 * comportement (les methodes appliquent les regles metier, elles ne se contentent
 * pas de faire des getters/setters).
 */
public class Invoice {

    private final InvoiceId id;
    private final String clientName;
    private final Money amount;
    private final LocalDate issuedAt;
    private InvoiceStatus status;
    private final List<Object> domainEvents = new ArrayList<>();

    private Invoice(InvoiceId id, String clientName, Money amount, LocalDate issuedAt, InvoiceStatus status) {
        this.id = id;
        this.clientName = clientName;
        this.amount = amount;
        this.issuedAt = issuedAt;
        this.status = status;
    }

    /**
     * Factory metier : c'est ici que vivent les regles de creation, pas dans le Use Case.
     */
    public static Invoice create(String clientName, Money amount) {
        if (clientName == null || clientName.isBlank()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        }
        Invoice invoice = new Invoice(InvoiceId.newId(), clientName, amount, LocalDate.now(), InvoiceStatus.DRAFT);
        invoice.domainEvents.add(new InvoiceCreatedEvent(invoice.id.value(), clientName, amount.amount()));
        return invoice;
    }

    public static Invoice reconstitute(InvoiceId id, String clientName, Money amount, LocalDate issuedAt, InvoiceStatus status) {
        return new Invoice(id, clientName, amount, issuedAt, status);
    }

    public void markAsPaid() {
        if (status != InvoiceStatus.DRAFT) {
            throw new IllegalStateException("Seule une facture en brouillon peut etre marquee payee");
        }
        this.status = InvoiceStatus.PAID;
    }

    public InvoiceId id() { return id; }
    public String clientName() { return clientName; }
    public Money amount() { return amount; }
    public LocalDate issuedAt() { return issuedAt; }
    public InvoiceStatus status() { return status; }
    public List<Object> pullDomainEvents() {
        List<Object> events = List.copyOf(domainEvents);
        domainEvents.clear();
        return events;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Invoice invoice)) return false;
        return Objects.equals(id, invoice.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    /**
     * Value Object representant l'identite de la facture. Evite de faire circuler
     * un UUID nu dans tout le code, ce qui empeche de le confondre avec l'id d'une
     * autre entite (CustomerId par exemple).
     */
    public record InvoiceId(UUID value) {
        public static InvoiceId newId() { return new InvoiceId(UUID.randomUUID()); }
        public static InvoiceId of(String raw) { return new InvoiceId(UUID.fromString(raw)); }
    }
}
