<?php

declare(strict_types=1);

namespace App\Modules\Billing\Infrastructure\Providers;

use App\Modules\Billing\Domain\Repositories\InvoiceRepositoryInterface;
use App\Modules\Billing\Infrastructure\Persistence\EloquentInvoiceRepository;
use Illuminate\Support\ServiceProvider;

/**
 * Point de cablage du module. Enregistre le binding entre l'interface du Domain
 * et son implementation Infrastructure, et charge les routes propres au module.
 * A enregistrer dans bootstrap/providers.php.
 */
final class BillingServiceProvider extends ServiceProvider
{
    public function register(): void
    {
        $this->app->bind(InvoiceRepositoryInterface::class, EloquentInvoiceRepository::class);
    }

    public function boot(): void
    {
        $this->loadRoutesFrom(__DIR__ . '/../../Presentation/routes.php');
    }
}
