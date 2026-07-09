<?php

declare(strict_types=1);

namespace App\Modules\Billing\Domain\Repositories;

use App\Modules\Billing\Domain\Entities\Invoice;

/**
 * Port du Domain. Interface pure, aucune dependance a Eloquent. L'implementation
 * concrete vit dans la couche Infrastructure.
 */
interface InvoiceRepositoryInterface
{
    public function save(Invoice $invoice): void;

    public function findById(string $id): ?Invoice;
}
