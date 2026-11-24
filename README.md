# TP6 — Patterns de création : conteneur d'agents

Activité pratique N°6 (ENSET, GLSID, Pr. Mohamed YOUSSFI) — Yousef ELHAID.
Réponse à l'exemple d'examen **« Examen design pattern et Programmation Orientée Aspect »** : un conteneur d'agents (instance unique) gère des agents ; chaque agent gère des transactions, s'abonne à d'autres agents et traite les notifications avec une stratégie changeable à l'exécution. Java 21, Maven, AspectJ.

## Exigence → pattern → classes

| Exigence de l'énoncé | Pattern | Classes |
|---|---|---|
| Créer une transaction | **Builder** | `Transaction`, `Transaction.TransactionBuilder` |
| Souscription + notification à chaque ajout | **Observer** | `Subject`, `Observer`, `TransactionEvent`, `Agent` |
| Plusieurs façons de traiter une notification, changeables à l'exécution | **Strategy** | `NotificationStrategy`, `DefaultStrategy`, `ScoringStrategy`, `HistoryStrategy` |
| Conteneur en instance unique | **Singleton** | `Container` |
| Brancher un afficheur VGA sur un port HDMI | **Adapter** | `HDMI`, `HdmiScreen`, `VGA`, `VgaAdapter` |
| Copier un agent (Q5) | **Prototype** | `Agent` (`Cloneable`), `NotificationStrategy.copy()` |
| Recettes de construction (Q5) | **Director** | `TransactionDirector` |
| Créer une stratégie par son nom (Q5) | **Factory** | `StrategyFactory` |
| Journalisation, cache, sécurité | **AOP** | `LogAspect`, `CacheAspect`, `SecurityAspect` |

## Diagramme de classes (Q1)

```mermaid
classDiagram
    direction LR

    class Transaction {
        -String id
        -LocalDate date
        -double montant
        -TransactionType type
        -Transaction(TransactionBuilder)
        +builder() TransactionBuilder$
    }
    class TransactionBuilder {
        +id(String) TransactionBuilder
        +date(LocalDate) TransactionBuilder
        +montant(double) TransactionBuilder
        +type(TransactionType) TransactionBuilder
        +build() Transaction
    }
    class TransactionType {
        <<enumeration>>
        VENTE
        ACHAT
    }
    class TransactionDirector {
        +vente(id, date, montant) Transaction$
        +achat(id, date, montant) Transaction$
    }

    class Subject {
        <<interface>>
        +subscribe(Observer)
        +unsubscribe(Observer)
        +notifyObservers(TransactionEvent)
    }
    class Observer {
        <<interface>>
        +update(TransactionEvent)
    }
    class TransactionEvent {
        <<record>>
        +String agentName
        +Transaction transaction
    }
    class Agent {
        -String name
        +addTransaction(Transaction)
        +getMaxTransaction() Transaction
        +display()
        +subscribeTo(Agent)
        +unsubscribeFrom(Agent)
        +setStrategy(NotificationStrategy)
        +clone() Agent
        +cloneAs(String) Agent
    }

    class NotificationStrategy {
        <<interface>>
        +handle(String, TransactionEvent)
        +copy() NotificationStrategy
    }
    class DefaultStrategy
    class ScoringStrategy {
        -double score
    }
    class HistoryStrategy {
        -List~TransactionEvent~ history
    }
    class StrategyFactory {
        +create(String) NotificationStrategy$
    }

    class Container {
        <<singleton>>
        -Container INSTANCE$
        -Map~String, Agent~ agents
        +getInstance() Container$
        +addAgent(Agent)
        +removeAgent(String) Agent
        +findAgent(String) Optional~Agent~
        +showState()
        +setDisplay(HDMI)
    }
    class HDMI {
        <<interface>>
        +display(String)
    }
    class HdmiScreen
    class VgaAdapter
    class VGA {
        +print(String)
    }

    class Log {
        <<annotation>>
    }
    class Cachable {
        <<annotation>>
    }
    class SecuredBy {
        <<annotation>>
        +String[] roles
    }
    class LogAspect {
        <<aspect>>
    }
    class CacheAspect {
        <<aspect>>
    }
    class SecurityAspect {
        <<aspect>>
    }
    class SecurityContext {
        +authenticate(String, String)$
        +logout()$
        +hasAnyRole(String...)$
    }
    class User {
        <<record>>
        +String username
        +String password
        +List~String~ roles
    }

    Transaction +-- TransactionBuilder : classe interne
    TransactionBuilder ..> Transaction : crée
    Transaction --> "1" TransactionType
    TransactionDirector ..> TransactionBuilder : utilise

    Subject <|.. Agent
    Observer <|.. Agent
    Agent "1" o-- "0..*" Transaction : transactions
    Agent "1" o-- "0..*" Observer : abonnés
    Agent ..> TransactionEvent : émet
    Subject ..> TransactionEvent
    Observer ..> TransactionEvent
    TransactionEvent --> "1" Transaction

    Agent "1" --> "1" NotificationStrategy : strategy
    NotificationStrategy <|.. DefaultStrategy
    NotificationStrategy <|.. ScoringStrategy
    NotificationStrategy <|.. HistoryStrategy
    StrategyFactory ..> NotificationStrategy : crée

    Container "1" o-- "0..*" Agent : agents (HashMap)
    Container "1" --> "0..1" HDMI : display
    HDMI <|.. HdmiScreen
    HDMI <|.. VgaAdapter
    VgaAdapter "1" --> "1" VGA : adapte

    LogAspect ..> Log : intercepte
    CacheAspect ..> Cachable : intercepte
    SecurityAspect ..> SecuredBy : intercepte
    SecurityAspect ..> SecurityContext
    SecurityContext --> "2" User
    Agent ..> Log
    Agent ..> Cachable
    Container ..> SecuredBy
```

## Structure des packages

```
ma.enset
├── Application            tests T1…T12, X1, X2
├── model                  TransactionType, Transaction (+ TransactionBuilder), Agent
├── director               TransactionDirector
├── observer               Subject, Observer, TransactionEvent
├── strategy               NotificationStrategy, DefaultStrategy, ScoringStrategy, HistoryStrategy
├── factory                StrategyFactory
├── container              Container (Singleton)
├── display                HDMI, HdmiScreen
├── legacy                 VGA
├── adapter                VgaAdapter
├── annotations            Log, Cachable, SecuredBy
├── security               SecurityContext, User
└── aspects                LogAspect, CacheAspect, SecurityAspect
```

## Aspects (Q6)

| Aspect | Annotation | Type d'advice | Pointcut | Rôle |
|---|---|---|---|---|
| `LogAspect` | `@Log` | `@Around` | `execution(* *(..)) && @annotation(ma.enset.annotations.Log)` | Affiche la durée d'exécution (ms), même si la méthode lance une exception |
| `CacheAspect` | `@Cachable` | `@Around` + `@AfterReturning` | `execution(* *(..)) && @annotation(...Cachable)` ; invalidation sur `Agent.addTransaction` | Garde le résultat par (agent, méthode, arguments) ; vidé à chaque nouvelle transaction |
| `SecurityAspect` | `@SecuredBy(roles = {...})` | `@Around` | `execution(* *(..)) && @annotation(securedBy)` | Refuse l'appel si non authentifié ou sans le bon rôle |

Ordre : **Sécurité → Log → Cache → méthode** (`@DeclarePrecedence` sur `LogAspect`). Utilisateurs de démo : `root` / `1234` (`ADMIN`, `USER`), `user1` / `1234` (`USER`).

## Q5 — Autres patterns

- **Prototype** : `Agent implements Cloneable`. `clone()` fait `super.clone()` puis copie la liste de transactions et la stratégie (copie profonde) et vide les abonnés. `cloneAs(nom)` renomme la copie.
- **Director** : `TransactionDirector.vente(...)` / `achat(...)` regroupent les recettes de construction courantes du Builder.
- **Factory** : `StrategyFactory.create("DEFAULT" | "SCORING" | "HISTORY")` choisit une stratégie à partir d'un texte.

## Lancer

```bash
mvn -q clean compile exec:java                      # tous les tests
mvn -q compile exec:java -Dexec.args="T3"           # un seul test
```

Toujours passer par Maven : le bouton Run normal d'IntelliJ compile avec `javac` et les aspects ne seraient pas tissés.

| Test | Contenu |
|---|---|
| T1 | Builder (ordre des appels, champs obligatoires, montant) |
| T2 | Agent (affichage, plus grand montant) |
| T3 | Observer (abonnement, désabonnement, doublon, auto-abonnement) |
| T4 | Strategy (scoring, historique, changement à l'exécution, lambda) |
| T5 | Container (ajout, recherche, suppression, doublon) |
| T6 | Singleton (une instance, 10 threads, zone critique 1000 agents) |
| T7 | Adapter HDMI / VGA |
| T8 | Prototype (copie profonde) |
| T9 | `@Log` |
| T10 | `@Cachable` |
| T11 | `@SecuredBy` : accès autorisés |
| T12 | `@SecuredBy` : accès refusés, état inchangé |
| X1 | Director |
| X2 | Factory |
