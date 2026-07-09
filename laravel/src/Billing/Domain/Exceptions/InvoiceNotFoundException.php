<?php

declare(strict_types=1);

namespace App\Modules\Billing\Domain\Exceptions;

use RuntimeException;

final class InvoiceNotFoundException extends RuntimeException
{
    public static function withId(string $invoiceId): self
    {
        return new self("Facture introuvable : {$invoiceId}");
    }
}
