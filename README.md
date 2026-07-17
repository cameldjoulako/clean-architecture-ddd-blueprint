# Clean Architecture + DDD Blueprint

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](./LICENSE)
![Java](https://img.shields.io/badge/Java-21%2B-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen)
![PHP](https://img.shields.io/badge/PHP-8.2%2B-777bb4)
![Laravel](https://img.shields.io/badge/Laravel-11.x-ff2d20)
![Angular](https://img.shields.io/badge/Angular-21%2B-dd0031)
![Status](https://img.shields.io/badge/status-active-success)

**🇫🇷 [Français](#-français) | 🇬🇧 [English](#-english)**

Reference implementation of Clean Architecture + Domain-Driven Design,
applied across two backend stacks (Spring Boot/Java and Laravel/PHP) and one
frontend stack (Angular), so the same architectural principles can be
reproduced in any project. The frontend is not a copy-paste of the backend
layering : `angular/README.md` documents where it deliberately diverges and
why.
Implémentation de référence de la Clean Architecture + DDD, appliquée sur
deux stacks backend (Spring Boot/Java et Laravel/PHP) et une stack frontend
(Angular), pour que les mêmes principes architecturaux puissent être
reproduits sur n'importe quel projet. Le frontend n'est pas un copier-coller
du découpage backend : `angular/README.md` documente où et pourquoi il s'en
écarte volontairement.

---

## 🇫🇷 Français

Ce dépôt est une référence d'architecture destinée à être donnée telle quelle à
une IA de génération de code (Claude Code, Copilot, etc.) pour qu'elle
respecte des règles strictes et cohérentes, quel que soit le framework backend
utilisé (Spring Boot/Java, Laravel/PHP, NestJS, Symfony...). Les principes
sont indépendants du langage. Trois implémentations concrètes sont fournies
dans ce dépôt à titre d'exemple : `spring-boot/`, `laravel/` et `angular/`,
toutes construites autour du même bounded context fictif "Billing"
(facturation), avec un seul cas d'usage câblé de bout en bout : créer une
facture. `angular/` consomme réellement l'endpoint `POST /api/billing/invoices`
tel qu'exposé par `laravel/` (contrat JSON snake_case) : les trois dossiers
forment un flux complet, pas trois exemples isolés. Attention cependant,
`spring-boot/` expose le même endpoint mais en camelCase par défaut (aucune
`property-naming-strategy` Jackson configurée) : les deux backends ne
renvoient pas exactement le même JSON pour ce cas d'usage. Voir
`angular/README.md` pour brancher l'exemple frontend sur l'un ou l'autre.

**Le frontend ne duplique pas la structure backend à l'identique.** Angular
n'a ni base de données à cacher, ni ORM à isoler : forcer un Repository ou un
Domain Event bus derrière une seule API HTTP ajouterait de l'indirection sans
aucun bénéfice réel. Les sections 1 à 6 ci-dessous décrivent le modèle à 4
couches tel qu'il s'applique au backend ; la section 7 explique le modèle
adapté à 3 couches côté Angular, et pourquoi.

### Comment utiliser ce dépôt

- **Comme référence de lecture** : parcours `README.md` (ce fichier) pour les
  règles générales, puis `spring-boot/README.md`, `laravel/README.md` ou
  `angular/README.md` pour le détail du flux d'exécution dans la stack qui
  t'intéresse.
- **Comme base de code copiable** : le dossier `spring-boot/src`,
  `laravel/src` ou `angular/src` peut être copié directement dans un projet
  réel. Chaque README de stack explique le câblage nécessaire (dépendances
  Maven, migration et Service Provider pour Laravel, route et service pour
  Angular).
- **Comme contexte pour une IA** : donne ce dépôt en contexte à ton assistant
  de code, puis utilise `AI_PROMPT_GUIDE.md` pour lui demander de générer un
  nouveau bounded context en respectant exactement les mêmes règles.

Aucune installation n'est nécessaire pour lire ou copier le code : il n'y a
pas de build à lancer, ce dépôt est un gabarit, pas une application
exécutable.

### 1. Principe fondamental : la règle de dépendance

Le code est organisé en quatre couches concentriques. Une couche ne peut
connaître que les couches situées strictement en dessous d'elle dans cette
liste. Jamais l'inverse.

```
Presentation  -->  Application  -->  Domain
                          ^
                          |
                   Infrastructure
```

- Le **Domain** ne dépend de rien. Ni de Spring, ni d'Eloquent, ni d'aucune
  librairie d'infrastructure. C'est du code métier pur.
- L'**Application** dépend uniquement du Domain. Elle orchestre les cas
  d'usage.
- L'**Infrastructure** dépend du Domain (elle implémente ses interfaces) et
  parfois de l'Application. Elle contient tout ce qui touche la base de
  données, les API externes, le framework.
- La **Presentation** dépend de l'Application. Elle expose les cas d'usage au
  monde extérieur (HTTP, CLI, message queue).

Une violation typique et interdite : un contrôleur qui appelle directement le
repository Eloquent ou l'EntityManager JPA en court-circuitant l'Application.
Une autre violation fréquente : une entité de Domain qui hérite d'une classe
du framework (`Model` Eloquent, annotations JPA directement sur l'objet
métier si on vise la pureté totale).

### 2. Les quatre couches en détail

**Domain (le cœur, le métier).** Contient : Entités, Value Objects, Domain
Events, exceptions métier, interfaces de repository (les ports, jamais les
implémentations), Domain Services. Interdit : imports de framework, accès
base de données, appels HTTP, dépendance à l'Application ou à la Presentation.

**Application (les cas d'usage).** Contient : Use Cases (ou Command/Query
Handlers si tu fais du CQRS), DTO d'entrée/sortie, Application Services.
Rôle : traduire une intention en appel(s) au Domain, sans contenir de règle
métier elle-même.

**Infrastructure (les détails techniques).** Contient : implémentations
concrètes des repositories, entités ORM (JPA, Eloquent), configuration
Spring ou Service Provider Laravel, clients d'API tierces. Rôle : c'est la
seule couche autorisée à connaître le framework et la base de données.

**Presentation (les points d'entrée).** Contient : Contrôleurs REST,
Request/Response DTO, mappers. Rôle : traduire une requête HTTP en appel à un
Use Case, et le résultat en réponse HTTP. Aucune logique métier ici.

### 3. Table de correspondance entre stacks

| Concept DDD                    | Spring Boot / Java                                    | Laravel / PHP                                   |
| ------------------------------ | ----------------------------------------------------- | ----------------------------------------------- |
| Entité de domaine              | classe Java simple (POJO)                             | classe PHP simple (pas de trait Eloquent)       |
| Value Object                   | `record` Java (immuable)                              | classe PHP `readonly` (PHP 8.2+)                |
| Interface de repository (port) | interface Java dans `domain.repository`               | interface PHP dans `Domain/Repositories`        |
| Implémentation du repository   | `@Repository` dans `infrastructure.persistence`       | classe dans `Infrastructure/Persistence`        |
| Entité ORM                     | `@Entity` JPA, classe séparée                         | Eloquent `Model`, classe séparée                |
| Use Case                       | classe Java avec une méthode `execute()`              | classe PHP avec une méthode `execute()`         |
| Injection de dépendances       | constructeur + `@Service`/`@Component`                | constructeur + binding dans le Service Provider |
| Câblage des interfaces         | détection automatique par Spring, ou `@Configuration` | `bind()` dans le `ServiceProvider`              |
| Point d'entrée HTTP            | `@RestController`                                     | `Controller` Laravel classique                  |
| Validation d'entrée            | Bean Validation (`@Valid`, `@NotNull`)                | `FormRequest` avec règles `rules()`             |
| Événement de domaine           | classe Java, `ApplicationEventPublisher`              | classe PHP, dispatcher Laravel                  |

### 4. Règles de nommage

- Un Use Case = un verbe à l'infinitif + le nom du concept :
  `CreateInvoiceUseCase`, `CancelOrderUseCase`. Jamais de Use Case
  fourre-tout du type `InvoiceService` qui fait dix choses différentes.
- Une interface de repository porte le suffixe `Repository` (Java) ou
  `RepositoryInterface` (PHP) et vit dans le Domain.
- L'implémentation technique porte un préfixe explicite : `JpaInvoiceRepository`
  ou `EloquentInvoiceRepository`.
- Les DTO d'entrée de l'Application s'appellent `XxxCommand` ou `XxxQuery`, pas
  `XxxRequest` (réservé à la Presentation).
- Un Value Object est toujours immuable, se valide lui-même à la construction,
  et ne possède pas d'identité technique.

### 5. Checklist pour ajouter un nouveau bounded context

1. Créer le dossier du module au même niveau que les autres, jamais imbriqué
   dans un autre bounded context.
2. Créer les quatre sous-dossiers : `Domain`, `Application`, `Infrastructure`,
   `Presentation`.
3. Écrire d'abord le Domain, sans penser à la base de données.
4. Écrire le Use Case dans l'Application, en dépendant uniquement de
   l'interface de repository du Domain.
5. Écrire l'implémentation du repository dans l'Infrastructure, et câbler
   l'injection de dépendance.
6. Écrire le contrôleur dans la Presentation.
7. Pour communiquer avec un autre bounded context : jamais d'appel direct,
   passer par un Domain Event ou une interface du Domain.

### 6. Faire respecter l'architecture avec des tests automatiques

- **Java/Spring Boot** : ArchUnit, pour écrire des tests du type "aucune
  classe du package `domain` ne doit dépendre du package `infrastructure`".
- **PHP/Laravel** : Deptrac, ou les règles d'architecture de Pest
  (`pest-plugin-arch`).

Sans cet outillage, la discipline d'architecture se dégrade inévitablement
avec le temps et le nombre de développeurs (ou d'IA) qui touchent au code.

### 7. Frontend (Angular) : une adaptation, pas un copier-coller

`angular/` applique les mêmes principes que les sections 1 à 6 (code métier
isolé du framework, une seule source de vérité pour les règles, la
Presentation ne contient aucune logique métier) mais **pas la même structure
à 4 couches**. Le détail complet, avec le code, est dans
[`angular/README.md`](./angular/README.md) ; voici le résumé.

| Ce qui reste (mêmes principes)                          | Ce qui change (structure adaptée)                                                             |
| --------------------------------------------------------- | -------------------------------------------------------------------------------------------- |
| Le Domain ne dépend d'aucun framework                     | Application + Infrastructure fusionnées dans un seul service Angular (`BillingService`)      |
| Une seule source de vérité pour la validation métier       | Pas de port `Repository` : le service appelle `HttpClient` directement, une seule fois       |
| La Presentation ne contient aucune règle métier             | Pas de bus d'événements générique : un service dédié et nommé si un vrai découplage s'impose |

**Pourquoi.** Un Repository backend existe parce qu'il y a une vraie
techno de persistance à cacher, avec des implémentations réellement
interchangeables (Eloquent aujourd'hui, autre chose demain, un mock en
test). Un Domain Event backend découple des modules qui ne doivent
littéralement pas se connaître, parfois à travers une queue asynchrone.
Aucune de ces deux justifications ne tient pour une feature Angular qui
parle à une seule API : introduire ces couches quand même, ce serait forcer
un concept backend qui n'a pas d'équivalent réel côté frontend, uniquement
pour faire "pareil". La 4e couche redevient légitime seulement quand une
deuxième implémentation réelle existe (ex: cache offline IndexedDB en
parallèle du réseau) — voir `angular/README.md` pour ce cas précis.

---

## 🇬🇧 English

This repository is an architecture reference meant to be handed as-is to an
AI code generation assistant (Claude Code, Copilot, etc.) so it follows
strict, consistent rules regardless of the backend framework in use (Spring
Boot/Java, Laravel/PHP, NestJS, Symfony...). The principles are
language-agnostic. Three concrete implementations are provided as examples:
`spring-boot/`, `laravel/` and `angular/`, all built around the same
fictional "Billing" bounded context, with a single use case wired end to
end: creating an invoice. `angular/` genuinely calls `POST
/api/billing/invoices` as exposed by `laravel/` (snake_case JSON contract):
the three folders form one complete flow, not three isolated samples. Note
that `spring-boot/` exposes the same endpoint but in camelCase by default (no
Jackson `property-naming-strategy` configured): the two backends do not
return exactly the same JSON for this use case. See `angular/README.md` to
wire the frontend example to either one.

**The frontend does not copy the backend structure as-is.** Angular has no
database to hide and no ORM to isolate: forcing a Repository or a Domain
Event bus behind a single HTTP API would add indirection with no real
benefit. Sections 1 to 6 below describe the four-layer model as it applies
to the backend; section 7 explains the adapted three-layer model on the
Angular side, and why.

### How to use this repo

- **As reading reference**: start with this `README.md` for the general
  rules, then `spring-boot/README.md`, `laravel/README.md` or
  `angular/README.md` for the execution flow of the stack you care about.
- **As copyable code**: the `spring-boot/src`, `laravel/src` or `angular/src`
  folder can be copied directly into a real project. Each stack README
  explains the required wiring (Maven dependencies, migration and Service
  Provider for Laravel, route and service for Angular).
- **As AI context**: feed this repo to your coding assistant, then use
  `AI_PROMPT_GUIDE.md` to ask it to generate a new bounded context following
  the exact same rules.

No installation is required to read or copy the code: there is no build to
run, this repository is a blueprint, not a runnable application.

### 1. Core principle: the dependency rule

The code is organized into four concentric layers. A layer can only know
about the layers strictly below it in this list. Never the other way around.

```
Presentation  -->  Application  -->  Domain
                          ^
                          |
                   Infrastructure
```

- **Domain** depends on nothing. Not Spring, not Eloquent, not any
  infrastructure library. Pure business code.
- **Application** depends only on the Domain. It orchestrates use cases.
- **Infrastructure** depends on the Domain (it implements its interfaces) and
  sometimes on the Application. It holds everything related to the database,
  external APIs, and the framework.
- **Presentation** depends on the Application. It exposes use cases to the
  outside world (HTTP, CLI, message queue).

A typical forbidden violation: a controller that calls the Eloquent
repository or the JPA EntityManager directly, bypassing the Application.
Another common one: a Domain entity that extends a framework class (Eloquent
`Model`, JPA annotations directly on the business object if aiming for full
purity).

### 2. The four layers in detail

**Domain (the core, the business logic).** Contains: Entities, Value
Objects, Domain Events, business exceptions, repository interfaces (ports,
never implementations), Domain Services. Forbidden: framework imports,
database access, HTTP calls, dependency on Application or Presentation.

**Application (the use cases).** Contains: Use Cases (or Command/Query
Handlers for CQRS), input/output DTOs, Application Services. Role: translate
an intent into call(s) to the Domain, without containing business rules
itself.

**Infrastructure (the technical details).** Contains: concrete repository
implementations, ORM entities (JPA, Eloquent), Spring configuration or
Laravel Service Provider, third-party API clients. Role: the only layer
allowed to know about the framework and the database.

**Presentation (the entry points).** Contains: REST Controllers,
Request/Response DTOs, mappers. Role: translate an HTTP request into a Use
Case call, and the result into an HTTP response. No business logic here.

### 3. Stack correspondence table

| DDD Concept                 | Spring Boot / Java                            | Laravel / PHP                                 |
| --------------------------- | --------------------------------------------- | --------------------------------------------- |
| Domain entity               | plain Java class (POJO)                       | plain PHP class (no Eloquent trait)           |
| Value Object                | Java `record` (immutable)                     | `readonly` PHP class (PHP 8.2+)               |
| Repository interface (port) | Java interface in `domain.repository`         | PHP interface in `Domain/Repositories`        |
| Repository implementation   | `@Repository` in `infrastructure.persistence` | class in `Infrastructure/Persistence`         |
| ORM entity                  | JPA `@Entity`, separate class                 | Eloquent `Model`, separate class              |
| Use Case                    | Java class with an `execute()` method         | PHP class with an `execute()` method          |
| Dependency injection        | constructor + `@Service`/`@Component`         | constructor + binding in the Service Provider |
| Interface wiring            | auto-detected by Spring, or `@Configuration`  | `bind()` in the `ServiceProvider`             |
| HTTP entry point            | `@RestController`                             | standard Laravel `Controller`                 |
| Input validation            | Bean Validation (`@Valid`, `@NotNull`)        | `FormRequest` with `rules()`                  |
| Domain event                | Java class, `ApplicationEventPublisher`       | PHP class, Laravel dispatcher                 |

### 4. Naming conventions

- A Use Case = an infinitive verb + the concept name: `CreateInvoiceUseCase`,
  `CancelOrderUseCase`. Never a catch-all Use Case like `InvoiceService` doing
  ten different things.
- A repository interface carries the `Repository` (Java) or
  `RepositoryInterface` (PHP) suffix and lives in the Domain.
- The technical implementation carries an explicit prefix:
  `JpaInvoiceRepository` or `EloquentInvoiceRepository`.
- Application input DTOs are named `XxxCommand` or `XxxQuery`, not
  `XxxRequest` (reserved for Presentation).
- A Value Object is always immutable, validates itself on construction, and
  has no technical identity.

### 5. Checklist for adding a new bounded context

1. Create the module folder at the same level as the others, never nested
   inside another bounded context.
2. Create the four subfolders: `Domain`, `Application`, `Infrastructure`,
   `Presentation`.
3. Write the Domain first, without thinking about the database.
4. Write the Use Case in the Application, depending only on the Domain's
   repository interface.
5. Write the repository implementation in the Infrastructure, and wire the
   dependency injection.
6. Write the controller in the Presentation.
7. To communicate with another bounded context: never call it directly, go
   through a Domain Event or a Domain interface.

### 6. Enforcing the architecture with automated tests

- **Java/Spring Boot**: ArchUnit, to write tests such as "no class in the
  `domain` package may depend on the `infrastructure` package".
- **PHP/Laravel**: Deptrac, or Pest's architecture rules
  (`pest-plugin-arch`).

Without this tooling, architectural discipline inevitably erodes over time
as more developers (or AI assistants) touch the codebase.

### 7. Frontend (Angular): an adaptation, not a copy-paste

`angular/` applies the same principles as sections 1 to 6 (business code
isolated from the framework, one single source of truth for the rules, the
Presentation contains no business logic) but **not the same four-layer
structure**. The full detail, with the code, is in
[`angular/README.md`](./angular/README.md); here is the summary.

| What stays (same principles)                          | What changes (adapted structure)                                                        |
| -------------------------------------------------------- | ---------------------------------------------------------------------------------------- |
| Domain depends on no framework                            | Application + Infrastructure merged into a single Angular service (`BillingService`)     |
| One single source of truth for business validation        | No `Repository` port: the service calls `HttpClient` directly, only one implementation   |
| Presentation contains no business rule                     | No generic event bus: a dedicated, named service only if real decoupling is needed       |

**Why.** A backend Repository exists because there is a real persistence
technology to hide, with genuinely interchangeable implementations
(Eloquent today, something else tomorrow, a mock in tests). A backend
Domain Event decouples modules that literally must not know about each
other, sometimes across an async queue. Neither justification holds for an
Angular feature talking to a single API: introducing these layers anyway
would force a backend concept with no real frontend equivalent, purely to
"look the same". The fourth layer becomes legitimate again only once a
second real implementation exists (e.g. an offline IndexedDB cache running
alongside the network) — see `angular/README.md` for that exact case.

---

## License / Licence

MIT © 2026 [Camel Léonce Djoulako](https://cameldjoulako.com), see
[LICENSE](./LICENSE).
