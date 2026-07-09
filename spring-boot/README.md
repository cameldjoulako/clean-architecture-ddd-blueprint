# Bounded context "Billing" en Spring Boot

Exemple complet, câblé de bout en bout, d'un cas d'usage unique : créer une facture.
Sert de référence pour créer tout nouveau bounded context dans le projet.

## Flux d'exécution

```
POST /api/billing/invoices
  -> InvoiceController (Presentation)
    -> InvoiceWebMapper.toCommand()
    -> CreateInvoiceUseCase.execute() (Application)
      -> Invoice.create() (Domain, règles métier + validation)
      -> InvoiceRepository.save() (interface Domain)
        -> InvoiceRepositoryImpl (Infrastructure, implémente l'interface)
          -> InvoiceJpaRepository (Spring Data)
      -> ApplicationEventPublisher.publishEvent(InvoiceCreatedEvent)
    -> InvoiceDTO
  -> InvoiceResponse.fromDTO()
```

## Points d'attention

- `Invoice` (Domain) ne contient aucune annotation JPA. `InvoiceJpaEntity`
  (Infrastructure) est une classe séparée, dédiée à la persistance.
- Spring détecte automatiquement `InvoiceRepositoryImpl` comme implémentation de
  l'interface `InvoiceRepository` grâce à `@Repository`, aucune configuration
  manuelle de binding n'est nécessaire (contrairement à Laravel).
- Pour ajouter un nouveau Use Case (ex: `MarkInvoiceAsPaidUseCase`), créer une
  nouvelle classe dans `application/usecase/`, jamais une méthode supplémentaire
  dans `CreateInvoiceUseCase`.
- Pour tester ce Use Case unitairement, il suffit de mocker `InvoiceRepository`
  et `ApplicationEventPublisher`, sans démarrer de contexte Spring ni de base de
  données (`@ExtendWith(MockitoExtension.class)`).

## Dépendances Maven minimales pour que ce squelette compile

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

Adapte le package racine `com.company.billing` au nom réel de ton projet
(par exemple `com.aroolia.fintrack.billing`).
