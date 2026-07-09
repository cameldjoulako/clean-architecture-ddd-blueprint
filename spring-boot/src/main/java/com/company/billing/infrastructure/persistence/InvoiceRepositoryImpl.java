package com.company.billing.infrastructure.persistence;

import com.company.billing.domain.model.Invoice;
import com.company.billing.domain.repository.InvoiceRepository;
import com.company.billing.domain.valueobject.Money;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Implementation concrete du port InvoiceRepository defini dans le Domain.
 * C'est la seule classe autorisee a faire le pont entre l'entite metier Invoice
 * et l'entite technique InvoiceJpaEntity.
 */
@Repository
public class InvoiceRepositoryImpl implements InvoiceRepository {

    private final InvoiceJpaRepository jpaRepository;

    public InvoiceRepositoryImpl(InvoiceJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(Invoice invoice) {
        InvoiceJpaEntity entity = new InvoiceJpaEntity(
                invoice.id().value(),
                invoice.clientName(),
                invoice.amount().amount(),
                invoice.amount().currency(),
                invoice.issuedAt(),
                invoice.status().name()
        );
        jpaRepository.save(entity);
    }

    @Override
    public Optional<Invoice> findById(Invoice.InvoiceId id) {
        return jpaRepository.findById(id.value()).map(entity -> Invoice.reconstitute(
                new Invoice.InvoiceId(entity.getId()),
                entity.getClientName(),
                Money.of(entity.getAmount(), entity.getCurrency()),
                entity.getIssuedAt(),
                com.company.billing.domain.model.InvoiceStatus.valueOf(entity.getStatus())
        ));
    }
}
