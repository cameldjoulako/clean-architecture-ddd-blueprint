<?php

declare(strict_types=1);

namespace App\Modules\Billing\Domain\ValueObjects;

use InvalidArgumentException;

/**
 * Value Object : immuable (readonly), se valide a la construction, pas
 * d'identite technique. Aucune dependance a Laravel ici.
 */
final readonly class Money
{
    public function __construct(
        public float $amount,
        public string $currency,
    ) {
        if ($amount < 0) {
            throw new InvalidArgumentException('Le montant ne peut pas etre negatif');
        }
        if (trim($currency) === '') {
            throw new InvalidArgumentException('La devise est obligatoire');
        }
    }

    public function add(Money $other): self
    {
        if ($this->currency !== $other->currency) {
            throw new InvalidArgumentException("Impossible d'additionner deux devises differentes");
        }

        return new self($this->amount + $other->amount, $this->currency);
    }
}
