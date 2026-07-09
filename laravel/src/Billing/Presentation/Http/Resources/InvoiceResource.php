<?php

declare(strict_types=1);

namespace App\Modules\Billing\Presentation\Http\Resources;

use App\Modules\Billing\Application\DTOs\InvoiceDTO;
use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

final class InvoiceResource extends JsonResource
{
    public function __construct(private readonly InvoiceDTO $dto)
    {
        parent::__construct($dto);
    }

    public function toArray(Request $request): array
    {
        return [
            'id' => $this->dto->id,
            'client_name' => $this->dto->clientName,
            'amount' => $this->dto->amount,
            'currency' => $this->dto->currency,
            'issued_at' => $this->dto->issuedAt,
            'status' => $this->dto->status,
        ];
    }
}
