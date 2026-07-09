# Bounded context "Billing" en Laravel

Exemple complet, câblé de bout en bout, d'un cas d'usage unique : créer une facture.
Sert de référence pour créer tout nouveau bounded context dans le projet.

## Flux d'exécution

```
POST /api/billing/invoices
  -> CreateInvoiceRequest (Presentation, validation)
    -> InvoiceController::store() (Presentation)
      -> CreateInvoiceUseCase::execute() (Application)
        -> Invoice::create() (Domain, règles métier + validation)
        -> InvoiceRepositoryInterface::save() (interface Domain)
          -> EloquentInvoiceRepository (Infrastructure, implémente l'interface)
            -> InvoiceModel (Eloquent)
        -> Dispatcher::dispatch(InvoiceCreated)
      -> InvoiceDTO
    -> InvoiceResource
```

## Installation dans un projet Laravel existant

1. Copier le dossier `src/Billing` dans `app/Modules/Billing` (ou dans un dossier
   `src/` à la racine avec un autoload PSR-4 dédié dans `composer.json`, au choix).
2. Adapter le namespace `App\Modules\Billing` si l'emplacement choisi diffère.
3. Enregistrer le `BillingServiceProvider` dans `bootstrap/providers.php` :

```php
return [
    // ...
    App\Modules\Billing\Infrastructure\Providers\BillingServiceProvider::class,
];
```

4. Créer la migration correspondant à `InvoiceModel` :

```php
Schema::create('invoices', function (Blueprint $table) {
    $table->uuid('id')->primary();
    $table->string('client_name');
    $table->decimal('amount', 10, 2);
    $table->string('currency', 3);
    $table->date('issued_at');
    $table->string('status')->default('draft');
    $table->timestamps();
});
```

## Points d'attention

- `Invoice` (Domain) n'étend jamais `Illuminate\Database\Eloquent\Model`.
  `InvoiceModel` (Infrastructure) est la classe Eloquent, séparée.
- Contrairement à Spring Boot, Laravel ne détecte pas automatiquement quelle
  classe implémente `InvoiceRepositoryInterface` : le binding est déclaré
  explicitement dans `BillingServiceProvider::register()`.
- Pour ajouter un nouveau Use Case (ex: `MarkInvoiceAsPaidUseCase`), créer une
  nouvelle classe dans `Application/UseCases/`, jamais une méthode supplémentaire
  dans `CreateInvoiceUseCase`.
- Pour tester ce Use Case unitairement (Pest ou PHPUnit), il suffit de mocker
  `InvoiceRepositoryInterface`, sans base de données ni HTTP kernel.
- Les routes du module ne sont jamais ajoutées dans `routes/api.php` : elles
  restent dans `Presentation/routes.php`, chargées par le Service Provider.
