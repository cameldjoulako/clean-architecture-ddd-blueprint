<?php

declare(strict_types=1);

use App\Modules\Billing\Presentation\Http\Controllers\InvoiceController;
use Illuminate\Support\Facades\Route;

/**
 * Routes propres au module Billing, chargees par le BillingServiceProvider.
 * Elles ne sont jamais declarees dans le routes/api.php global.
 */
Route::prefix('api/billing')->group(function () {
    Route::post('invoices', [InvoiceController::class, 'store']);
});
