<?php

declare(strict_types=1);

namespace App\Modules\Billing\Domain\Events;

/**
 * Domain Event. Fait partie du langage metier, publie quand une facture est
 * creee. Un listener dans un autre module (Notification, par exemple) peut y
 * reagir sans que Billing ait besoin de le connaitre.
 */
final class InvoiceCreated
{
    public function __construct(
        public readonly string $invoiceId,
        public readonly string $clientName,
        public readonly float $amount,
    ) {
    }
}
