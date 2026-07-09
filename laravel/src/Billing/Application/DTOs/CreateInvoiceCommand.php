<?php

declare(strict_types=1);

namespace App\Modules\Billing\Application\DTOs;

/**
 * DTO d'entree de l'Application. Different d'un FormRequest : celui-ci ne connait
 * rien du HTTP, il peut aussi bien etre construit depuis une commande Artisan, un
 * job en queue ou un test unitaire.
 */
final readonly class CreateInvoiceCommand
{
    public function __construct(
        public string $clientName,
        public float $amount,
        public string $currency,
    ) {
    }
}
