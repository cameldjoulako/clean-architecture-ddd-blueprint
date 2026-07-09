package com.company.billing.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entite technique JPA, separee de l'entite de Domain (Invoice). C'est ce qui
 * permet au Domain de rester pur. Le mapping entre les deux se fait dans
 * InvoiceRepositoryImpl.
 */
@Entity
@Table(name = "invoices")
public class InvoiceJpaEntity {

    @Id
    private UUID id;
    private String clientName;
    private BigDecimal amount;
    private String currency;
    private LocalDate issuedAt;
    private String status;

    protected InvoiceJpaEntity() {
        // constructeur requis par JPA
    }

    public InvoiceJpaEntity(UUID id, String clientName, BigDecimal amount, String currency, LocalDate issuedAt, String status) {
        this.id = id;
        this.clientName = clientName;
        this.amount = amount;
        this.currency = currency;
        this.issuedAt = issuedAt;
        this.status = status;
    }

    public UUID getId() { return id; }
    public String getClientName() { return clientName; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public LocalDate getIssuedAt() { return issuedAt; }
    public String getStatus() { return status; }
}
