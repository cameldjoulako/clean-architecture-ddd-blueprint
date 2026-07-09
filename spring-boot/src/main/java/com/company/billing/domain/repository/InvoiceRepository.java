package com.company.billing.domain.repository;

import com.company.billing.domain.model.Invoice;

import java.util.Optional;

/**
 * Port du Domain. Interface pure, aucune dependance a Spring Data ou JPA.
 * L'implementation concrete vit dans la couche Infrastructure.
 */
public interface InvoiceRepository {
    void save(Invoice invoice);
    Optional<Invoice> findById(Invoice.InvoiceId id);
}
