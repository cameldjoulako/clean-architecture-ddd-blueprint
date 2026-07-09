<?php

declare(strict_types=1);

namespace App\Modules\Billing\Presentation\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

/**
 * FormRequest : contient les regles de validation HTTP. N'a rien a faire dans
 * le CreateInvoiceCommand de l'Application, lequel doit rester agnostique du
 * transport.
 */
final class CreateInvoiceRequest extends FormRequest
{
    public function authorize(): bool
    {
        return true;
    }

    public function rules(): array
    {
        return [
            'client_name' => ['required', 'string', 'min:2'],
            'amount' => ['required', 'numeric', 'min:0'],
            'currency' => ['required', 'string', 'size:3'],
        ];
    }
}
