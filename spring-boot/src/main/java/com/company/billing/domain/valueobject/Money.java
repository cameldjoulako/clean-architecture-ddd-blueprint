package com.company.billing.domain.valueobject;

import java.math.BigDecimal;

/**
 * Value Object : immuable, se valide a la construction, pas d'identite technique.
 * Deux Money avec le meme montant et la meme devise sont interchangeables (equals
 * genere automatiquement par le record).
 */
public record Money(BigDecimal amount, String currency) {

    public Money {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("Le montant ne peut pas etre negatif");
        }
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("La devise est obligatoire");
        }
    }

    public static Money of(BigDecimal amount, String currency) {
        return new Money(amount, currency);
    }

    public Money add(Money other) {
        assertSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currency);
    }

    private void assertSameCurrency(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Impossible d'additionner deux devises differentes");
        }
    }
}
