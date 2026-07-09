<?php

declare(strict_types=1);

namespace App\Modules\Billing\Domain\Entities;

use App\Modules\Billing\Domain\Events\InvoiceCreated;
use App\Modules\Billing\Domain\ValueObjects\Money;
use InvalidArgumentException;
use RuntimeException;

/**
 * Entite de domaine pure. Pas de trait Eloquent, pas d'extends Model. C'est un
 * objet metier avec une identite et un comportement, independant de toute
 * infrastructure de persistance.
 */
final class Invoice
{
    /** @var array<object> */
    private array $domainEvents = [];

    private function __construct(
        private readonly string $id,
        private readonly string $clientName,
        private readonly Money $amount,
        private readonly string $issuedAt,
        private string $status,
    ) {
    }

    public static function create(string $clientName, Money $amount): self
    {
        if (trim($clientName) === '') {
            throw new InvalidArgumentException('Le nom du client est obligatoire');
        }

        $invoice = new self(
            id: (string) \Illuminate\Support\Str::uuid(),
            clientName: $clientName,
            amount: $amount,
            issuedAt: now()->toDateString(),
            status: 'draft',
        );

        $invoice->domainEvents[] = new InvoiceCreated($invoice->id, $clientName, $amount->amount);

        return $invoice;
    }

    public static function reconstitute(string $id, string $clientName, Money $amount, string $issuedAt, string $status): self
    {
        return new self($id, $clientName, $amount, $issuedAt, $status);
    }

    public function markAsPaid(): void
    {
        if ($this->status !== 'draft') {
            throw new RuntimeException('Seule une facture en brouillon peut etre marquee payee');
        }

        $this->status = 'paid';
    }

    public function id(): string { return $this->id; }
    public function clientName(): string { return $this->clientName; }
    public function amount(): Money { return $this->amount; }
    public function issuedAt(): string { return $this->issuedAt; }
    public function status(): string { return $this->status; }

    /** @return array<object> */
    public function pullDomainEvents(): array
    {
        $events = $this->domainEvents;
        $this->domainEvents = [];

        return $events;
    }
}
