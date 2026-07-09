<?php

declare(strict_types=1);

namespace App\Modules\Billing\Presentation\Http\Controllers;

use App\Modules\Billing\Application\DTOs\CreateInvoiceCommand;
use App\Modules\Billing\Application\UseCases\CreateInvoiceUseCase;
use App\Modules\Billing\Presentation\Http\Requests\CreateInvoiceRequest;
use App\Modules\Billing\Presentation\Http\Resources\InvoiceResource;
use Illuminate\Http\JsonResponse;
use Illuminate\Routing\Controller;

/**
 * Point d'entree HTTP. Ne fait que : valider la requete (via CreateInvoiceRequest),
 * la traduire en Command, appeler le Use Case, traduire le resultat en Resource.
 * Aucune regle metier ne doit jamais apparaitre ici.
 */
final class InvoiceController extends Controller
{
    public function __construct(private readonly CreateInvoiceUseCase $createInvoiceUseCase)
    {
    }

    public function store(CreateInvoiceRequest $request): JsonResponse
    {
        $command = new CreateInvoiceCommand(
            clientName: $request->validated('client_name'),
            amount: (float) $request->validated('amount'),
            currency: $request->validated('currency'),
        );

        $dto = $this->createInvoiceUseCase->execute($command);

        return (new InvoiceResource($dto))->response()->setStatusCode(201);
    }
}
