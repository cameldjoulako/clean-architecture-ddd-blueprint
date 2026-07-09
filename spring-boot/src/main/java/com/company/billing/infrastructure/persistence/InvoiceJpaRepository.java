package com.company.billing.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Interface Spring Data. Purement technique, jamais utilisee en dehors de
 * l'Infrastructure.
 */
public interface InvoiceJpaRepository extends JpaRepository<InvoiceJpaEntity, UUID> {
}
