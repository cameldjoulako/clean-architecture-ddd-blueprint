<?php

declare(strict_types=1);

namespace App\Modules\Billing\Application\UseCases;

use App\Modules\Billing\Application\DTOs\CreateInvoiceCommand;
use App\Modules\Billing\Application\DTOs\InvoiceDTO;
use App\Modules\Billing\Domain\Entities\Invoice;
use App\Modules\Billing\Domain\Repositories\InvoiceRepositoryInterface;
use App\Modules\Billing\Domain\ValueObjects\Money;
use Illuminate\Contracts\Events\Dispatcher;

/**
 * Use Case : une seule responsabilite, un seul point d'entree (execute).
 * Ne depend que d'interfaces du Domain (InvoiceRepositoryInterface), jamais
 * d'une classe Eloquent concrete. C'est cette regle qui rend le Use Case
 * testable unitairement avec un simple mock, sans base de donnees.
 */
final class CreateInvoiceUseCase
{
    public function __construct(
        private readonly InvoiceRepositoryInterface $invoiceRepository,
        private readonly Dispatcher $eventDispatcher,
    ) {
    }

    public function execute(CreateInvoiceCommand $command): InvoiceDTO
    {
        $invoice = Invoice::create(
            $command->clientName,
            new Money($command->amount, $command->currency),
        );

        $this->invoiceRepository->save($invoice);

        foreach ($invoice->pullDomainEvents() as $event) {
            $this->eventDispatcher->dispatch($event);
        }

        return InvoiceDTO::fromDomain($invoice);
    }
}
