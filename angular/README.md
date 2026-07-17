# Bounded context "Billing" en Angular

Exemple complet, cablé de bout en bout, d'un cas d'usage unique : créer une
facture, en appelant `POST /api/billing/invoices`. Sert de référence pour
créer toute nouvelle feature frontend dans le projet.

**Attention au contrat JSON, il diffère selon le backend choisi.**
`billing.service.ts` est câblé sur le contrat **snake_case** tel qu'exposé
par `laravel/` (`client_name`, `issued_at`, voir `InvoiceResource.php`). Le
module `spring-boot/` expose le **même** endpoint mais en **camelCase**
(`clientName`, `issuedAt`) : `InvoiceResponse` est un `record` Java sérialisé
par Jackson sans configuration `property-naming-strategy`, donc dans sa casse
par défaut. Les deux backends de ce dépôt ne renvoient donc pas exactement le
même JSON pour un cas d'usage identique. Pour brancher cet exemple Angular
sur `spring-boot/` tel quel, deux options : ajouter
`spring.jackson.property-naming-strategy: SNAKE_CASE` côté Spring Boot, ou
adapter le mapping snake_case -> camelCase dans `toDomain()` /
`ApiCreateInvoicePayload` ci-dessous.

## Flux d'exécution

```
CreateInvoiceComponent (Presentation, formulaire + Validators UX)
  -> BillingService.createInvoice() (couche unique Application + Infrastructure)
    -> assertValidInvoiceDraft() (regle metier, models/invoice.rules.ts)
    -> HttpClient.post('/api/billing/invoices')
    -> mapping ApiInvoice (snake_case) -> Invoice (camelCase)
  -> Invoice (retourne au composant via l'Observable, submitting()/error() en Signals)
```

## Installation dans un projet Angular existant

1. Copier `src/app/features/billing` dans `src/app/features/billing` du
   projet cible (adapter `features/` si le projet utilise déjà une autre
   convention de dossier racine).
2. Enregistrer une route :

```ts
{
  path: 'factures/nouvelle',
  loadComponent: () =>
    import('./features/billing/pages/create-invoice/create-invoice.component').then(
      (m) => m.CreateInvoiceComponent,
    ),
}
```

3. Adapter l'URL dans `billing.service.ts` : remplacer le chemin relatif
   `/api/billing/invoices` par `${environment.apiUrl}/billing/invoices` si le
   projet cible utilise `environment.ts` (cas standard Angular CLI).

## Pourquoi 3 couches et pas 4

`spring-boot/` et `laravel/` séparent Domain / Application / Infrastructure /
Presentation parce que chaque couche a une vraie raison d'exister
séparément : le Domain doit rester testable sans base de données,
l'Infrastructure doit pouvoir changer d'ORM sans toucher au métier.

Côté frontend, pour une feature qui parle à une seule API, cette séparation
n'a pas la même justification :

- **Pas de Repository.** Un Repository backend existe pour cacher la techno
  de persistance derrière une interface, avec de vraies implémentations
  interchangeables. Ici, il n'y a qu'une seule chose derrière l'interface :
  cette API. Un port avec une seule implémentation pour toujours n'est pas de
  l'abstraction, c'est de l'indirection : `BillingService` appelle
  `HttpClient` directement, exactement comme les autres services de feature
  du projet.
- **Pas de Domain Event / bus.** Les Domain Events backend découplent des
  modules qui ne doivent littéralement pas se connaître. Dans une seule
  application Angular, une feature qui doit réagir à une autre peut
  l'injecter directement. Si un vrai besoin de découplage apparaît (fan-out
  vers plusieurs features indépendantes), créer un service dédié et nommé
  pour ce rôle précis, jamais un bus générique.
- **Application et Infrastructure sont fusionnées** dans `billing.service.ts`
  : un seul `@Injectable({ providedIn: 'root' })` qui appelle l'API, mappe la
  réponse et porte l'état (`submitting`, `error` en Signals). C'est la même
  responsabilité que le couple Use Case + Repository côté backend, sans le
  découpage, parce que rien ici ne justifie la frontière.

Ce qui, en revanche, reste identique en principe au backend :

- **Le Domain reste pur.** `models/invoice.model.ts` et
  `models/invoice.rules.ts` n'importent rien d'Angular. `assertValidInvoiceDraft()`
  est la seule source de vérité métier, appelée à la fois par les Validators
  Reactive Forms (feedback UX immédiat) et par `BillingService` avant l'appel
  HTTP.
- **La Presentation ne contient aucune règle métier** et n'accède jamais à
  `HttpClient` directement, seulement à `BillingService`.

### Quand ajouter une vraie 4e couche

Seulement si une **deuxième implémentation réelle** apparaît : par exemple un
panier offline-first avec un cache IndexedDB en parallèle de l'appel HTTP,
synchronisés l'un avec l'autre. Dans ce cas précis, extraire un port
(`abstract class` : une interface TypeScript disparaît à la compilation et
n'est pas utilisable comme jeton d'injection Angular) et deux implémentations
redevient justifié, à la manière de `InvoiceRepositoryInterface` côté
Laravel. Ne pas l'introduire par anticipation.

## Points d'attention

- `Invoice` (Domain) n'a pas d'`id` avant que le serveur ne le confirme :
  contrairement au backend qui génère l'UUID avant persistance, le frontend
  n'est pas la source de vérité. `CreateInvoicePayload` (avant envoi) et
  `Invoice` (après réponse serveur) sont volontairement deux types distincts.
- Pour tester `BillingService` unitairement, `HttpTestingController` suffit
  (pattern Angular standard) : pas besoin de mock de repository.
- Pour ajouter un nouveau cas d'usage (ex: marquer une facture payée), ajouter
  une méthode à `BillingService`, pas une nouvelle classe : ce n'est un
  problème que si le service devient un fourre-tout sans rapport avec
  Billing, auquel cas c'est le signe qu'il faut un nouveau bounded context,
  pas une nouvelle couche.
