<?php

declare(strict_types=1);

namespace App\Modules\Billing\Application\DTOs;

use App\Modules\Billing\Domain\Entities\Invoice;

/**
 * DTO de sortie de l'Application. Sert a ne jamais exposer directement l'entite
 * de Domain en dehors de ses frontieres.
 */
final readonly class InvoiceDTO
{
    public function __construct(
        public string $id,
        public string $clientName,
        public float $amount,
        public string $currency,
        public string $issuedAt,
        public string $status,
    ) {
    }

    public static function fromDomain(Invoice $invoice): self
    {
        return new self(
            id: $invoice->id(),
            clientName: $invoice->clientName(),
            amount: $invoice->amount()->amount,
            currency: $invoice->amount()->currency,
            issuedAt: $invoice->issuedAt(),
            status: $invoice->status(),
        );
    }
}
