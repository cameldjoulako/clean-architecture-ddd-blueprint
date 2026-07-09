<?php

declare(strict_types=1);

namespace App\Modules\Billing\Infrastructure\Persistence;

use App\Modules\Billing\Domain\Entities\Invoice;
use App\Modules\Billing\Domain\Repositories\InvoiceRepositoryInterface;
use App\Modules\Billing\Domain\ValueObjects\Money;

/**
 * Implementation concrete du port InvoiceRepositoryInterface defini dans le
 * Domain. C'est la seule classe autorisee a faire le pont entre l'entite
 * metier Invoice et le model Eloquent InvoiceModel.
 */
final class EloquentInvoiceRepository implements InvoiceRepositoryInterface
{
    public function save(Invoice $invoice): void
    {
        InvoiceModel::query()->updateOrCreate(
            ['id' => $invoice->id()],
            [
                'client_name' => $invoice->clientName(),
                'amount' => $invoice->amount()->amount,
                'currency' => $invoice->amount()->currency,
                'issued_at' => $invoice->issuedAt(),
                'status' => $invoice->status(),
            ]
        );
    }

    public function findById(string $id): ?Invoice
    {
        $model = InvoiceModel::query()->find($id);

        if ($model === null) {
            return null;
        }

        return Invoice::reconstitute(
            id: $model->id,
            clientName: $model->client_name,
            amount: new Money((float) $model->amount, $model->currency),
            issuedAt: (string) $model->issued_at,
            status: $model->status,
        );
    }
}
