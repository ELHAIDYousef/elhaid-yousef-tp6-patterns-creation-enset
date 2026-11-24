# TP6 — Patterns de création : conteneur d'agents

> Activité Pratique N°6 · ENSET · GLSID · Pr. Mohamed YOUSSFI · réalisé par **Yousef ELHAID**.
> Ce README est le **document de rendu** : il contient le sujet, les diagrammes, le code, les sorties des tests et les décisions.

## Sommaire

1. [Contexte](#contexte)
2. [Résumé de l'énoncé](#résumé-de-lénoncé)
3. [Les 6 questions](#les-6-questions)
4. [Q1 Diagramme de classes](#q1-diagramme-de-classes)
5. [Q2 Transaction et Builder](#q2-transaction-et-builder)
6. [Q3 Agent](#q3-agent)
7. [Q4 Container](#q4-container)
8. [Q5 Autres patterns](#q5-autres-patterns)
9. [Q6 Aspects techniques](#q6-aspects-techniques)
10. [Tests](#tests)
11. [Décisions de conception](#décisions-de-conception)
12. [Notions clés](#notions-clés)
13. [Lancer le projet](#lancer-le-projet)

## Contexte

| Élément | Valeur |
|---|---|
| École | **ENSET** — filière **GLSID** |
| Professeur | **Pr. Mohamed YOUSSFI** |
| Activité | **Activité Pratique N°6** — Patterns de création : **Singleton**, **Builder**, **Prototype** |
| Sujet traité | Exemple d'examen « Examen design pattern et Programmation Orientée Aspect » |
| Vidéo de référence | [Patterns Builder, Singleton et Prototype](https://www.youtube.com/watch?v=c46mTB9o2qo) |
| Technologies | **Java 21**, **Maven**, **AspectJ** (tissage à la compilation). Pas de Lombok, pas de Spring, pas de JUnit |

## Résumé de l'énoncé

- Un **conteneur d'agents** existe en **une seule instance** et gère un `HashMap<String, Agent>` (clé = nom).
- Un **agent** (défini par son nom) gère des **transactions** : `id`, `date`, `montant`, `type` (Vente ou Achat).
- Une transaction se crée avec le pattern **Builder**.
- Un agent peut **s'abonner** à d'autres agents ; chaque ajout de transaction **notifie** les abonnés avec un événement (nom de l'agent + transaction).
- L'agent traite la notification avec une **stratégie** changeable à l'exécution : par défaut, `ScoringStrategy` (solde), `HistoryStrategy` (historique), et d'autres.
- Le conteneur **délègue son affichage** à un afficheur **HDMI** ; un afficheur **VGA** doit pouvoir être branché aussi.
- Trois **aspects** : `@Log` (durée), `@Cachable` (plus grand montant), `@SecuredBy(roles = {...})` (utilisateur, mot de passe, rôles).

## Les 6 questions

| Question | Énoncé (résumé) | Section |
|---|---|---|
| **Q1** | Diagramme de classes simplifié, avec les bons patterns | [Q1 Diagramme de classes](#q1-diagramme-de-classes) |
| **Q2** | Implémenter et tester `Transaction` | [Q2 Transaction et Builder](#q2-transaction-et-builder) |
| **Q3** | Implémenter et tester `Agent` | [Q3 Agent](#q3-agent) |
| **Q4** | Implémenter et tester `Container` | [Q4 Container](#q4-container) |
| **Q5** | Proposer d'autres patterns utiles | [Q5 Autres patterns](#q5-autres-patterns) |
| **Q6** | Aspects `@Log`, `@Cachable`, `@SecuredBy` | [Q6 Aspects techniques](#q6-aspects-techniques) |

---

## Q1 Diagramme de classes

### Exigence → pattern → classes

| Exigence de l'énoncé | Pattern | Classes |
|---|---|---|
| Créer une transaction | **Builder** | `Transaction`, `Transaction.TransactionBuilder` |
| Souscription + notification à chaque ajout | **Observer** | `Subject`, `Observer`, `TransactionEvent`, `Agent` |
| Traitement de la notification, changeable à l'exécution | **Strategy** | `NotificationStrategy`, `DefaultStrategy`, `ScoringStrategy`, `HistoryStrategy` |
| Conteneur en instance unique | **Singleton** | `Container` |
| Brancher un afficheur VGA sur un port HDMI | **Adapter** | `HDMI`, `HdmiScreen`, `VGA`, `VgaAdapter` |
| Copier un agent | **Prototype** | `Agent` (`Cloneable`), `NotificationStrategy.copy()` |
| Recettes de construction | **Director** | `TransactionDirector` |
| Choisir une stratégie par son nom | **Factory** | `StrategyFactory` |
| Journalisation, cache, sécurité | **AOP** | `LogAspect`, `CacheAspect`, `SecurityAspect` |

### Diagramme global (simplifié)

```mermaid
classDiagram
    direction LR

    class Container {
        <<singleton>>
        +getInstance() Container$
        +addAgent(Agent)
        +findAgent(String) Optional~Agent~
        +showState()
    }
    class Agent {
        -String name
        +addTransaction(Transaction)
        +getMaxTransaction() Transaction
        +subscribeTo(Agent)
        +clone() Agent
    }
    class Transaction {
        -String id
        -double montant
        +builder() TransactionBuilder$
    }
    class TransactionBuilder {
        +build() Transaction
    }
    class TransactionType {
        <<enumeration>>
        VENTE
        ACHAT
    }
    class Subject {
        <<interface>>
    }
    class Observer {
        <<interface>>
        +update(TransactionEvent)
    }
    class TransactionEvent {
        <<record>>
    }
    class NotificationStrategy {
        <<interface>>
        +handle(String, TransactionEvent)
    }
    class DefaultStrategy
    class ScoringStrategy
    class HistoryStrategy
    class HDMI {
        <<interface>>
        +display(String)
    }
    class HdmiScreen
    class VgaAdapter
    class VGA

    Container "1" o-- "0..*" Agent : HashMap
    Container --> "0..1" HDMI : display
    Agent "1" o-- "0..*" Transaction
    Agent ..|> Subject
    Agent ..|> Observer
    Agent --> "1" NotificationStrategy
    Agent ..> TransactionEvent
    Transaction +-- TransactionBuilder
    Transaction --> TransactionType
    NotificationStrategy <|.. DefaultStrategy
    NotificationStrategy <|.. ScoringStrategy
    NotificationStrategy <|.. HistoryStrategy
    HDMI <|.. HdmiScreen
    HDMI <|.. VgaAdapter
    VgaAdapter --> VGA
```

Les aspects, annotations et patterns bonus ont leur propre diagramme dans chaque section.

### Structure des packages

```text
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

---

## Q2 Transaction et Builder

### Pattern Builder

**Problème** — « Pour créer une transaction, il faut utiliser le pattern **Builder** ».

**Solution** — **Classe interne statique** `TransactionBuilder` ; `Transaction.builder()` renvoie un nouveau builder ; chaque méthode remplit un champ et **renvoie `this`** (appels enchaînés) ; `build()` vérifie les champs puis appelle un **constructeur privé**. `Transaction` est **immuable** : champs `final`, pas de setters.

```mermaid
classDiagram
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
    Transaction +-- TransactionBuilder
    TransactionBuilder ..> Transaction : build
```

**Code** (extrait réel)

```java
        public TransactionBuilder id(String id) {
            this.id = id;
            return this;
        }
    // [...]
        public Transaction build() {
            if (id == null || id.isEmpty()) {
                throw new IllegalStateException("Transaction incomplète : id obligatoire");
            }
            if (date == null) {
                throw new IllegalStateException("Transaction incomplète : date obligatoire");
            }
            if (type == null) {
                throw new IllegalStateException("Transaction incomplète : type obligatoire");
            }
            if (montant <= 0) {
                throw new IllegalStateException("Montant invalide : " + montant + " (il doit être strictement positif)");
            }
            return new Transaction(this);
        }
```

**Sortie** du test `T1` (`mvn -q clean compile exec:java -Dexec.args="T1"`)

```text
=== T1 : Builder ===
Attendu : T1 | 2026-11-20 | VENTE | 1500,00 ; T2 | 2026-11-21 | ACHAT | 400,00
Obtenu  : T1 | 2026-11-20 | VENTE | 1500,00 ; T2 | 2026-11-21 | ACHAT | 400,00
Attendu : refus -> Transaction incomplète : id obligatoire
Obtenu  : refus -> Transaction incomplète : id obligatoire
Attendu : refus -> Montant invalide : -50.0 (il doit être strictement positif)
Obtenu  : refus -> Montant invalide : -50.0 (il doit être strictement positif)
```

**Différence avec la vidéo** : dans la vidéo, le builder crée l'objet au début et remplit ses attributs. Ici, le builder **garde ses propres champs** et `build()` appelle le constructeur privé. Une transaction ne change donc plus après sa création, ce qui est plus sûr : elle est partagée entre plusieurs agents et gardée dans le cache.


---

## Q3 Agent

Un **agent** garde une liste de transactions, sait s'afficher et retourner la transaction au **plus grand montant**. Il combine deux patterns : **Observer** (abonnements) et **Strategy** (traitement des notifications).

**Test `T2`** — affichage et plus grand montant :

<details>
<summary>Sortie réelle de T2 (16 lignes)</summary>

```text
=== T2 : Agent ===
[LOG] Agent.addTransaction() exécutée en 0,282 ms
[LOG] Agent.addTransaction() exécutée en 0,008 ms
[LOG] Agent.addTransaction() exécutée en 0,004 ms
Attendu : affichage de A (3 transactions), max = T3 | 2026-11-22 | VENTE | 7000,00
Obtenu  :
Agent A (3 transaction(s))
  - T1 | 2026-11-20 | VENTE | 1500,00
  - T2 | 2026-11-21 | ACHAT | 400,00
  - T3 | 2026-11-22 | VENTE | 7000,00
[CACHE] Agent.getMaxTransaction() sur Agent A : calculé puis mis en cache
[LOG] Agent.getMaxTransaction() exécutée en 2,732 ms
          max = T3 | 2026-11-22 | VENTE | 7000,00
Attendu : refus -> Aucune transaction pour l'agent Z
[LOG] Agent.getMaxTransaction() : exception IllegalStateException après 0,093 ms
Obtenu  : refus -> Aucune transaction pour l'agent Z
```

</details>

### Pattern Observer

**Problème** — « A chaque fois qu'on ajoute une transaction à un agent, il faut notifier les autres agents qui ont fait une souscription ».

**Solution** — `Agent` est à la fois **`Subject`** (il a des abonnés) et **`Observer`** (il reçoit des événements). Mode **push** : l'événement `TransactionEvent` transporte le nom de l'agent et la transaction. La notification parcourt une **copie** de la liste des abonnés.

```mermaid
classDiagram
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
    class Agent
    Subject <|.. Agent
    Observer <|.. Agent
    Agent "1" o-- "0..*" Observer : abonnés
    Agent ..> TransactionEvent : émet
```

**Code** (extrait réel)

```java
    public void addTransaction(Transaction t) {
        transactions.add(t);
        notifyObservers(new TransactionEvent(name, t));
    }
    // [...]
    public void subscribe(Observer o) {
        if (o == this) {
            throw new IllegalArgumentException("Un agent ne peut pas s'abonner à lui-même");
        }
        if (!observers.contains(o)) {
            observers.add(o);
        }
    }
    // [...]
    public void notifyObservers(TransactionEvent e) {
        for (Observer o : List.copyOf(observers)) {
            o.update(e);
        }
    }
```

**Sortie** du test `T3` (`mvn -q clean compile exec:java -Dexec.args="T3"`)

<details>
<summary>Sortie réelle de T3 (20 lignes)</summary>

```text
=== T3 : Observer ===
Attendu : 2 notifications (B et C)
Obtenu  :
[B] notification : A a ajouté T1 | 2026-11-20 | VENTE | 1500,00
[C] notification : A a ajouté T1 | 2026-11-20 | VENTE | 1500,00
[LOG] Agent.addTransaction() exécutée en 7,979 ms
Attendu : 1 notification (B)
Obtenu  :
[B] notification : A a ajouté T2 | 2026-11-21 | ACHAT | 400,00
[LOG] Agent.addTransaction() exécutée en 0,080 ms
Attendu : toujours 1 notification (double abonnement ignoré)
Obtenu  :
[B] notification : A a ajouté T3 | 2026-11-22 | VENTE | 7000,00
[LOG] Agent.addTransaction() exécutée en 0,078 ms
Attendu : 0 notification (personne n'est abonné à B)
Obtenu  :
[LOG] Agent.addTransaction() exécutée en 0,005 ms
          (aucune ligne ci-dessus) abonnés de B = 0
Attendu : refus -> Un agent ne peut pas s'abonner à lui-même
Obtenu  : refus -> Un agent ne peut pas s'abonner à lui-même
```

</details>


**Séquence** : que se passe-t-il quand `A` ajoute une transaction et que `B` est abonné ?

```mermaid
sequenceDiagram
    participant U as Appelant
    participant A as Agent A
    participant B as Agent B
    participant S as Strategie de B
    U->>A: addTransaction(t)
    A->>A: transactions.add(t)
    A->>A: notifyObservers(event)
    loop pour chaque abonné
        A->>B: update(event)
        B->>S: handle("B", event)
        S-->>B: traitement terminé
    end
    A-->>U: retour
```

### Pattern Strategy

**Problème** — « l'agent doit pouvoir définir plusieurs stratégies de traitement de la notification [...] il peut changer de stratégie au moment de l'exécution ».

**Solution** — `NotificationStrategy` est une **interface fonctionnelle**. Trois implémentations : `DefaultStrategy`, `ScoringStrategy` (solde : VENTE `+`, ACHAT `-`), `HistoryStrategy` (historique). `agent.setStrategy(...)` change la stratégie **à l'exécution**, et une **lambda** suffit pour en créer une nouvelle sans modifier le code existant.

```mermaid
classDiagram
    class Agent {
        -NotificationStrategy strategy
        +setStrategy(NotificationStrategy)
        +update(TransactionEvent)
    }
    class NotificationStrategy {
        <<interface>>
        +handle(String, TransactionEvent)
    }
    class DefaultStrategy
    class ScoringStrategy {
        -double score
    }
    class HistoryStrategy {
        -List~TransactionEvent~ history
    }
    Agent "1" --> "1" NotificationStrategy
    NotificationStrategy <|.. DefaultStrategy
    NotificationStrategy <|.. ScoringStrategy
    NotificationStrategy <|.. HistoryStrategy
```

**Code** (extrait réel)

```java
@FunctionalInterface
public interface NotificationStrategy {
    void handle(String receiverName, TransactionEvent event);
    // [...]
    public void handle(String receiverName, TransactionEvent event) {
        double montant = event.transaction().getMontant();
        // VENTE : on ajoute le montant ; ACHAT : on le retranche
        boolean vente = event.transaction().getType() == TransactionType.VENTE;
        score += vente ? montant : -montant;
        System.out.println("[" + receiverName + "][Scoring] " + event.agentName() + " : "
                + event.transaction().getType() + " " + (vente ? "+" : "-")
                + String.format(Locale.FRANCE, "%.2f", montant)
                + " -> score = " + String.format(Locale.FRANCE, "%.2f", score));
    }
    // [...]
    public void update(TransactionEvent e) {
        strategy.handle(name, e);
    }
```

**Sortie** du test `T4` (`mvn -q clean compile exec:java -Dexec.args="T4"`)

<details>
<summary>Sortie réelle de T4 (27 lignes)</summary>

```text
=== T4 : Strategy — changement à l'exécution ===
[B][Scoring] A : VENTE +1000,00 -> score = 1000,00
[C][Historique] A : V1 enregistrée (1 notification(s) en historique)
[D] notification : A a ajouté V1 | 2026-11-20 | VENTE | 1000,00
[LOG] Agent.addTransaction() exécutée en 14,572 ms
[B][Scoring] A : ACHAT -300,00 -> score = 700,00
[C][Historique] A : A1 enregistrée (2 notification(s) en historique)
[D] notification : A a ajouté A1 | 2026-11-21 | ACHAT | 300,00
[LOG] Agent.addTransaction() exécutée en 0,241 ms
[B][Scoring] A : VENTE +2000,00 -> score = 2700,00
[C][Historique] A : V2 enregistrée (3 notification(s) en historique)
[D] notification : A a ajouté V2 | 2026-11-22 | VENTE | 2000,00
[LOG] Agent.addTransaction() exécutée en 0,204 ms
Attendu : score de B = 2700,00 ; historique de C = 3 notifications ; D : 3 lignes par défaut
Obtenu  : score de B = 2700,00 ; historique de C = 3 notifications
[B][Historique] A : A2 enregistrée (1 notification(s) en historique)
[C][Historique] A : A2 enregistrée (4 notification(s) en historique)
[D] notification : A a ajouté A2 | 2026-11-23 | ACHAT | 500,00
[LOG] Agent.addTransaction() exécutée en 0,175 ms
Attendu : B enregistre 1 notification dans son nouvel historique ; l'ancien score reste 2700,00
Obtenu  : historique de B = 1 ; ancien score = 2700,00
Attendu : 1 alerte chez D (V3 = 8000)
Obtenu  :
[B][Historique] A : V3 enregistrée (2 notification(s) en historique)
[C][Historique] A : V3 enregistrée (5 notification(s) en historique)
[D][Alerte] gros montant chez A
[LOG] Agent.addTransaction() exécutée en 0,212 ms
```

</details>


---

## Q4 Container

### Pattern Singleton

**Problème** — « Le conteneur d'agents existe en **une instance unique** dans l'application ».

**Solution** — L'instance est créée **une seule fois**, dans un **bloc statique**, au chargement de la classe. Le **constructeur est privé** et `getInstance()` renvoie l'instance. Comme le Singleton est **partagé par plusieurs threads**, son `HashMap` est une **zone critique** : les méthodes sont `synchronized`.

```mermaid
classDiagram
    class Container {
        <<singleton>>
        -Container INSTANCE$
        -Map~String, Agent~ agents
        -Container()
        +getInstance() Container$
        +addAgent(Agent)
        +removeAgent(String) Agent
        +findAgent(String) Optional~Agent~
    }
    Container "1" o-- "0..*" Agent
```

**Code** (extrait réel)

```java
    private static final Container INSTANCE;

    static {
        INSTANCE = new Container();
        System.out.println("[Singleton] Instanciation du conteneur d'agents");
    }

    private Container() {
    }
    // [...]
    public static Container getInstance() {
        return INSTANCE;
    }
    // [...]
    public synchronized int size() {
        return agents.size();
    }
```

**Sortie** du test `T6` (`mvn -q clean compile exec:java -Dexec.args="T6"`)

```text
=== T6 : Singleton ===
[Singleton] Instanciation du conteneur d'agents
Attendu : c1 == c2 : true ; message d'instanciation affiché une seule fois
Obtenu  : c1 == c2 : true
Attendu : l'agent ajouté avec c1 est trouvé avec c2 : true
[LOG] Container.findAgent() exécutée en 0,035 ms
Obtenu  : true
Attendu : 1 seule instance vue par 10 threads
Obtenu  : 1 instance(s)
Attendu : taille = 1000 (10 threads x 100 agents)
Obtenu  : taille = 1000
Note    : new Container() ne compile plus en dehors de la classe (constructeur privé).
```

> Autre façon vue dans la vidéo : créer l'instance au **premier appel** de `getInstance()` avec `if (instance == null)`. Il faut alors un `getInstance()` **`synchronized`**. Ici, le bloc statique évite ce besoin.


**Singleton et threads : la mise à jour perdue.** Sans synchronisation, deux threads qui ajoutent un agent en même temps font **lecture → calcul → écriture** et l'un écrase le travail de l'autre :

```mermaid
sequenceDiagram
    participant T1 as Thread 1
    participant M as Memoire du HashMap
    participant T2 as Thread 2
    T1->>M: lit la taille = 5
    T2->>M: lit la taille = 5
    T1->>T1: calcule 5 + 1 = 6
    T2->>T2: calcule 5 + 1 = 6
    T1->>M: écrit 6
    T2->>M: écrit 6
    Note over M: 2 ajouts, mais la taille vaut 6 au lieu de 7
```

**Mesure** : 10 threads ajoutent chacun 100 agents (attendu : **1000**), 5 essais.

| Essai | 1 | 2 | 3 | 4 | 5 |
|---|---|---|---|---|---|
| **Avant** `synchronized` | 946 | 998 | 964 | 963 | 985 |
| **Après** `synchronized` | 1000 | 1000 | 1000 | 1000 | 1000 |

Le résultat « avant » varie d'une machine à l'autre. Le coût de `synchronized` : les threads **attendent à tour de rôle** pour entrer dans la zone critique.

### Pattern Adapter

**Problème** — « Tout afficheur implémentant l'interface standard **HDMI** peut être branché au conteneur [...] Pour les afficheurs qui n'implémentent pas l'interface HDMI, par exemple **VGA**, il faudrait définir une solution ».

**Solution** — `VgaAdapter` **implémente `HDMI`** et contient un `VGA` (**adapter objet**, par composition). Il traduit `display(...)` en `print(...)`. Le `Container` ne connaît que `HDMI` : son code ne change pas.

```mermaid
classDiagram
    class Container {
        +setDisplay(HDMI)
        +showState()
    }
    class HDMI {
        <<interface>>
        +display(String)
    }
    class HdmiScreen
    class VgaAdapter {
        -VGA vga
    }
    class VGA {
        +print(String)
    }
    Container --> HDMI
    HDMI <|.. HdmiScreen
    HDMI <|.. VgaAdapter
    VgaAdapter --> VGA
```

**Code** (extrait réel)

```java
public class VgaAdapter implements HDMI {

    private final VGA vga;

    public VgaAdapter(VGA vga) {
        this.vga = vga;
    }

    @Override
    public void display(String content) {
        vga.print(content);
    }
    // [...]
    public synchronized void setDisplay(HDMI display) {
        this.display = display;
    }
```

**Sortie** du test `T7` (`mvn -q clean compile exec:java -Dexec.args="T7"`)

<details>
<summary>Sortie réelle de T7 (26 lignes)</summary>

```text
=== T7 : Adapter ===
[Singleton] Instanciation du conteneur d'agents
[LOG] Agent.addTransaction() exécutée en 0,294 ms
[LOG] Agent.addTransaction() exécutée en 0,012 ms
[LOG] Agent.addTransaction() exécutée en 0,007 ms
Attendu : refus -> Aucun afficheur branché au conteneur
[LOG] Container.showState() : exception IllegalStateException après 0,042 ms
Obtenu  : refus -> Aucun afficheur branché au conteneur
Attendu : lignes préfixées [HDMI], agents triés A puis B
Obtenu  :
[HDMI] Conteneur d'agents : 2 agent(s)
[HDMI] Agent A (2 transaction(s))
[HDMI]   - T1 | 2026-11-20 | VENTE | 1500,00
[HDMI]   - T2 | 2026-11-21 | ACHAT | 400,00
[HDMI] Agent B (1 transaction(s))
[HDMI]   - T3 | 2026-11-22 | VENTE | 7000,00
[LOG] Container.showState() exécutée en 7,145 ms
Attendu : les mêmes lignes préfixées [VGA] (Container inchangé)
Obtenu  :
[VGA] Conteneur d'agents : 2 agent(s)
[VGA] Agent A (2 transaction(s))
[VGA]   - T1 | 2026-11-20 | VENTE | 1500,00
[VGA]   - T2 | 2026-11-21 | ACHAT | 400,00
[VGA] Agent B (1 transaction(s))
[VGA]   - T3 | 2026-11-22 | VENTE | 7000,00
[LOG] Container.showState() exécutée en 0,415 ms
```

</details>


---

## Q5 Autres patterns

| Pattern | Idée dans cette application | Section |
|---|---|---|
| **Prototype** (thème du TP6) | Copier un agent | [Prototype](#pattern-prototype) |
| **Director** | Recettes de construction de transactions | [Director](#pattern-director) |
| **Factory** | Créer une stratégie à partir d'un nom | [Factory](#pattern-factory) |

### Pattern Prototype

**Problème** — Copier un agent (avec ses transactions et sa stratégie) sans le reconstruire à la main.

**Solution** — `Agent implements Cloneable`. `clone()` est `public`, renvoie `Agent`, appelle `super.clone()` (copie **superficielle**), puis copie à la main les objets composés (copie **profonde**) et remet les abonnés à zéro. `cloneAs(nom)` renomme la copie.

```mermaid
classDiagram
    class Agent {
        +clone() Agent
        +cloneAs(String) Agent
    }
    class Cloneable {
        <<interface>>
    }
    class NotificationStrategy {
        <<interface>>
        +copy() NotificationStrategy
    }
    Cloneable <|.. Agent
    Agent --> NotificationStrategy
```

**Code** (extrait réel)

```java
    // Prototype : copie profonde. La copie superficielle seule ferait partager
    // la même liste de transactions (et d'abonnés) aux deux agents.
    @Override
    public Agent clone() {
        try {
            Agent copie = (Agent) super.clone();
            copie.transactions = new ArrayList<>(transactions); // les transactions sont immuables : on peut les partager
            copie.observers = new ArrayList<>();                // la copie n'a pas d'abonnés
            copie.strategy = strategy.copy();                   // copie de la stratégie
            return copie;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
```

**Sortie** du test `T8` (`mvn -q clean compile exec:java -Dexec.args="T8"`)

<details>
<summary>Sortie réelle de T8 (16 lignes)</summary>

```text
=== T8 : Prototype ===
[LOG] Agent.addTransaction() exécutée en 0,304 ms
[LOG] Agent.addTransaction() exécutée en 0,008 ms
[A][Scoring] B : VENTE +1000,00 -> score = 1000,00
[LOG] Agent.addTransaction() exécutée en 3,956 ms
Attendu : score de A = 1000,00
Obtenu  : score de A = 1000,00
Attendu : A2 != A ; 2 transactions ; score 1000,00 ; 0 abonné
Obtenu  : A2 != A : true ; 2 transactions ; score 1000,00 ; 0 abonné
[LOG] Agent.addTransaction() exécutée en 0,008 ms
Attendu : A garde 2 transactions ; C n'est pas notifié (aucune ligne ci-dessus)
Obtenu  : A a 2 transactions ; A2 a 3
[A][Scoring] B : VENTE +200,00 -> score = 1200,00
[LOG] Agent.addTransaction() exécutée en 0,122 ms
Attendu : score de A = 1200,00 ; score de A2 = 1000,00
Obtenu  : score de A = 1200,00 ; score de A2 = 1000,00
```

</details>


**Copie superficielle ou profonde ?**

```mermaid
flowchart TD
    C["clone() de l'agent A"] --> SC["super.clone() : copie champ par champ"]
    SC --> P["Primitifs, String : copiés, sans risque"]
    SC --> O["Objets composés : liste, stratégie"]
    O --> Q{"Copie profonde ?"}
    Q -- "Non, copie superficielle" --> BAD["A et la copie partagent la même liste : un ajout dans l'une apparaît dans l'autre"]
    Q -- "Oui, clone() copie la liste et la stratégie" --> OK["Deux objets indépendants : A garde 2 transactions quand la copie en a 3"]
```

### Pattern Director

**Problème** — Les recettes de construction courantes d'une transaction (vente, achat) sont répétées partout.

**Solution** — `TransactionDirector` regroupe ces recettes à **un seul endroit** et utilise le builder.

```mermaid
classDiagram
    class TransactionDirector {
        +vente(String, LocalDate, double) Transaction$
        +achat(String, LocalDate, double) Transaction$
    }
    TransactionDirector ..> TransactionBuilder : utilise
    TransactionBuilder ..> Transaction : build
```

**Code** (extrait réel)

```java
    public static Transaction vente(String id, LocalDate date, double montant) {
        return Transaction.builder().id(id).date(date).montant(montant).type(TransactionType.VENTE).build();
    }

    public static Transaction achat(String id, LocalDate date, double montant) {
        return Transaction.builder().id(id).date(date).montant(montant).type(TransactionType.ACHAT).build();
    }
```

**Sortie** du test `X1` (`mvn -q clean compile exec:java -Dexec.args="X1"`)

```text
=== X1 : Director ===
Attendu : V1 | 2026-11-20 | VENTE | 1500,00 ; A1 | 2026-11-21 | ACHAT | 400,00
Obtenu  : V1 | 2026-11-20 | VENTE | 1500,00 ; A1 | 2026-11-21 | ACHAT | 400,00
Attendu : refus -> Montant invalide : 0.0 (il doit être strictement positif)
Obtenu  : refus -> Montant invalide : 0.0 (il doit être strictement positif)
```

### Pattern Factory

**Problème** — Choisir une stratégie à partir d'un texte (fichier, menu...).

**Solution** — `StrategyFactory.create(nom)` renvoie la bonne stratégie ; un nom inconnu est refusé.

```mermaid
classDiagram
    class StrategyFactory {
        +create(String) NotificationStrategy$
    }
    class NotificationStrategy {
        <<interface>>
    }
    StrategyFactory ..> NotificationStrategy : crée
```

**Code** (extrait réel)

```java
    public static NotificationStrategy create(String nom) {
        if (nom == null) {
            throw new IllegalArgumentException("Stratégie inconnue : null");
        }
        return switch (nom.toUpperCase()) {
            case "DEFAULT" -> new DefaultStrategy();
            case "SCORING" -> new ScoringStrategy();
            case "HISTORY" -> new HistoryStrategy();
            default -> throw new IllegalArgumentException("Stratégie inconnue : " + nom);
        };
    }
```

**Sortie** du test `X2` (`mvn -q clean compile exec:java -Dexec.args="X2"`)

```text
=== X2 : Factory ===
Attendu : DefaultStrategy, ScoringStrategy, HistoryStrategy
Obtenu  : DefaultStrategy, ScoringStrategy, HistoryStrategy
[B][Scoring] A : VENTE +1000,00 -> score = 1000,00
[LOG] Agent.addTransaction() exécutée en 7,869 ms
Attendu : B (stratégie créée par la factory) a un score de 1000,00
Obtenu  : 1000,00
Attendu : refus -> Stratégie inconnue : XYZ
Obtenu  : refus -> Stratégie inconnue : XYZ
```


---

## Q6 Aspects techniques

Les trois aspects sont écrits avec **AspectJ** (tissage à la compilation). Dans les classes métier, on ajoute **seulement des annotations**.

### Vue d'ensemble

| Aspect | Annotation | Advice | Pointcut | Rôle |
|---|---|---|---|---|
| `LogAspect` | `@Log` | `@Around` | `execution(* *(..)) && @annotation(...Log)` | Affiche la **durée** en ms, même en cas d'exception |
| `CacheAspect` | `@Cachable` | `@Around` + `@AfterReturning` | `execution(* *(..)) && @annotation(...Cachable)` | Garde le résultat par **(agent, méthode, arguments)** ; vidé à chaque nouvelle transaction |
| `SecurityAspect` | `@SecuredBy(roles = {...})` | `@Around` | `execution(* *(..)) && @annotation(securedBy)` | Refuse l'appel sans **authentification** ou sans le bon **rôle** |

```mermaid
classDiagram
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
        +hasAnyRole(String[])$
    }
    class User {
        <<record>>
        +String username
        +String password
        +List~String~ roles
    }
    LogAspect ..> Log
    CacheAspect ..> Cachable
    SecurityAspect ..> SecuredBy
    SecurityAspect ..> SecurityContext
    SecurityContext --> User
```

### Méthode → annotations

| Méthode | `@SecuredBy(roles = ...)` | `@Log` | `@Cachable` |
|---|---|---|---|
| `Agent.addTransaction` | `{"USER", "ADMIN"}` | oui | non |
| `Agent.getMaxTransaction` | non | oui | **oui** |
| `Container.addAgent` | `{"ADMIN"}` | non (1000 appels dans T6) | non |
| `Container.removeAgent` | `{"ADMIN"}` | oui | non |
| `Container.clear` | `{"ADMIN"}` | non | non |
| `Container.findAgent` | `{"USER", "ADMIN"}` | oui | non |
| `Container.showState` | `{"USER", "ADMIN"}` | oui | non |

Utilisateurs de démo (en mémoire, mots de passe **en clair** : en vrai, on garde un hash, par exemple BCrypt) : `root` / `1234` → `ADMIN`, `USER` ; `user1` / `1234` → `USER`.

> **Encadré : `execution(...)` évite le double advice.** Sans `execution(* *(..)) &&`, AspectJ intercepte aussi le join point **`call`** : l'advice s'exécuterait **deux fois** par appel. Avec `execution`, on obtient **une seule** ligne `[LOG]` par appel.

### Ordre des aspects

`@DeclarePrecedence("...SecurityAspect, ...LogAspect, ...CacheAspect")` donne l'ordre **Sécurité → Log → Cache → méthode**.

- La **sécurité** est à l'extérieur : un appel refusé n'est ni journalisé ni mis en cache.
- Le **log** est à l'extérieur du cache : sa durée montre aussi les appels servis par le cache.

### Q6a `@Log`

```java
    @Around("execution(* *(..)) && @annotation(ma.enset.annotations.Log)")
    public Object log(ProceedingJoinPoint jp) throws Throwable {
        String methode = jp.getSignature().getDeclaringType().getSimpleName() + "." + jp.getSignature().getName() + "()";
        long debut = System.nanoTime();
        try {
            Object resultat = jp.proceed();
            System.out.println("[LOG] " + methode + " exécutée en " + duree(debut));
            return resultat;
        } catch (Throwable e) {
            System.out.println("[LOG] " + methode + " : exception " + e.getClass().getSimpleName() + " après " + duree(debut));
            throw e;
        }
    }
```

<details>
<summary>Sortie réelle de T9 (15 lignes)</summary>

```text
=== T9 : @Log ===
[Singleton] Instanciation du conteneur d'agents
Attendu : une ligne [LOG] ... exécutée en x,xxx ms par méthode annotée (findAgent, 3 x addTransaction, getMaxTransaction)
Obtenu  :
[LOG] Container.findAgent() exécutée en 0,038 ms
[LOG] Agent.addTransaction() exécutée en 0,224 ms
[LOG] Agent.addTransaction() exécutée en 0,005 ms
[LOG] Agent.addTransaction() exécutée en 0,003 ms
[CACHE] Agent.getMaxTransaction() sur Agent A : calculé puis mis en cache
[LOG] Agent.getMaxTransaction() exécutée en 2,405 ms
          max = T3 | 2026-11-22 | VENTE | 7000,00
Attendu : [LOG] Agent.getMaxTransaction() : exception IllegalStateException après x,xxx ms, puis le refus
Obtenu  :
[LOG] Agent.getMaxTransaction() : exception IllegalStateException après 0,086 ms
          refus -> Aucune transaction pour l'agent Z
```

</details>

### Q6b `@Cachable`

Le cache est un `IdentityHashMap` : **une entrée par agent** (comparé par identité). `@AfterReturning` sur `Agent.addTransaction` **vide le cache** de l'agent : sans cela, on obtiendrait un ancien maximum.

```java
    @Around("execution(* *(..)) && @annotation(ma.enset.annotations.Cachable)")
    public Object cacher(ProceedingJoinPoint jp) throws Throwable {
        Object cible = jp.getTarget();
        String cle = jp.getSignature().toLongString() + Arrays.toString(jp.getArgs());
        String methode = jp.getSignature().getDeclaringType().getSimpleName() + "." + jp.getSignature().getName() + "()";
        Map<String, Object> cacheCible = cache.get(cible);
        if (cacheCible != null && cacheCible.containsKey(cle)) {
            System.out.println("[CACHE] " + methode + " sur " + cible + " : trouvé dans le cache");
            return cacheCible.get(cle);
        }
        Object resultat = jp.proceed(); // en cas d'exception, rien n'est mis en cache
        cache.computeIfAbsent(cible, k -> new HashMap<>()).put(cle, resultat);
        System.out.println("[CACHE] " + methode + " sur " + cible + " : calculé puis mis en cache");
        return resultat;
```

**Séquence** de `getMaxTransaction()` sur l'agent A (1er appel calculé, 2e appel servi par le cache). La méthode n'est pas `@SecuredBy` : l'aspect de sécurité ne s'applique pas ici.

```mermaid
sequenceDiagram
    participant U as Appelant
    participant L as LogAspect
    participant C as CacheAspect
    participant A as Agent A
    U->>L: getMaxTransaction()
    L->>C: proceed
    C->>C: cache de A vide
    C->>A: proceed
    A-->>C: T3
    C->>C: met T3 en cache
    C-->>L: T3 calculé puis mis en cache
    L-->>U: T3 et ligne LOG avec la durée
    U->>L: getMaxTransaction() 2e appel
    L->>C: proceed
    C->>C: T3 trouvé dans le cache
    C-->>L: T3 sans appeler l'agent
    L-->>U: T3 et ligne LOG plus courte
```

Quand la méthode est aussi annotée `@SecuredBy` (par exemple `Container.removeAgent`), la **sécurité passe en premier** :

```mermaid
sequenceDiagram
    participant U as Appelant
    participant S as SecurityAspect
    participant L as LogAspect
    participant M as Methode
    U->>S: removeAgent("A")
    alt non authentifié ou rôle manquant
        S-->>U: SecurityException, rien n'est exécuté ni journalisé
    else rôle accepté
        S->>L: proceed
        L->>M: proceed
        M-->>L: résultat
        L-->>U: résultat et ligne LOG
    end
```

<details>
<summary>Sortie réelle de T10 (23 lignes)</summary>

```text
=== T10 : @Cachable ===
[LOG] Agent.addTransaction() exécutée en 0,333 ms
[LOG] Agent.addTransaction() exécutée en 0,007 ms
[LOG] Agent.addTransaction() exécutée en 0,005 ms
Attendu : 1er appel calculé -> T3
[CACHE] Agent.getMaxTransaction() sur Agent A : calculé puis mis en cache
[LOG] Agent.getMaxTransaction() exécutée en 2,769 ms
Obtenu  : T3 | 2026-11-22 | VENTE | 7000,00
Attendu : 2e appel trouvé dans le cache -> T3, même objet : true
[CACHE] Agent.getMaxTransaction() sur Agent A : trouvé dans le cache
[LOG] Agent.getMaxTransaction() exécutée en 0,158 ms
Obtenu  : T3 | 2026-11-22 | VENTE | 7000,00, même objet : true
Attendu : cache vidé pour Agent A ; 3e appel calculé -> T4 | 2026-11-23 | VENTE | 9000,00
[CACHE] cache vidé pour Agent A (nouvelle transaction)
[LOG] Agent.addTransaction() exécutée en 1,341 ms
[CACHE] Agent.getMaxTransaction() sur Agent A : calculé puis mis en cache
[LOG] Agent.getMaxTransaction() exécutée en 0,083 ms
Obtenu  : T4 | 2026-11-23 | VENTE | 9000,00
[LOG] Agent.addTransaction() exécutée en 0,006 ms
Attendu : le 1er appel de B est calculé (B n'utilise pas le cache de A)
[CACHE] Agent.getMaxTransaction() sur Agent B : calculé puis mis en cache
[LOG] Agent.getMaxTransaction() exécutée en 0,061 ms
Obtenu  : T5 | 2026-11-24 | ACHAT | 300,00
```

</details>

### Q6c `@SecuredBy`

```java
    @Around(value = "execution(* *(..)) && @annotation(securedBy)", argNames = "jp,securedBy")
    public Object secure(ProceedingJoinPoint jp, SecuredBy securedBy) throws Throwable {
        String methode = jp.getSignature().getDeclaringType().getSimpleName() + "." + jp.getSignature().getName() + "()";
        List<String> roles = List.of(securedBy.roles());
        if (!SecurityContext.isAuthenticated()) {
            throw new SecurityException("Non authentifié : " + methode + " exige l'un des rôles " + roles);
        }
        if (!SecurityContext.hasAnyRole(securedBy.roles())) {
            User u = SecurityContext.getCurrentUser();
            throw new SecurityException("Accès refusé (403) : " + methode + " exige l'un des rôles " + roles
                    + " (utilisateur = " + u.username() + ", rôles = " + u.roles() + ")");
        }
        return jp.proceed();
    }
}
```

<details>
<summary>Sortie réelle de T11 (16 lignes)</summary>

```text
=== T11 : Sécurité — accès autorisés ===
[Singleton] Instanciation du conteneur d'agents
Attendu : root (ADMIN, USER) : addAgent, addTransaction, findAgent, removeAgent passent
[LOG] Agent.addTransaction() exécutée en 0,438 ms
[LOG] Container.findAgent() exécutée en 0,022 ms
[LOG] Container.removeAgent() exécutée en 0,008 ms
Obtenu  : agent A ajouté, 1 transaction, trouvé = true, B ajouté puis supprimé, taille = 1
Attendu : user1 (USER) : findAgent, addTransaction, showState passent
[LOG] Container.findAgent() exécutée en 0,004 ms
[LOG] Agent.addTransaction() exécutée en 0,009 ms
Obtenu  : trouvé = true, A a 2 transactions ; état :
[HDMI] Conteneur d'agents : 1 agent(s)
[HDMI] Agent A (2 transaction(s))
[HDMI]   - T1 | 2026-11-20 | VENTE | 1500,00
[HDMI]   - T2 | 2026-11-21 | ACHAT | 400,00
[LOG] Container.showState() exécutée en 7,812 ms
```

</details>

```text
=== T12 : Sécurité — accès refusés, état inchangé ===
[Singleton] Instanciation du conteneur d'agents
Attendu : refus -> Authentification refusée : identifiants incorrects
Obtenu  : refus -> Authentification refusée : identifiants incorrects
Attendu : refus -> Non authentifié : Container.addAgent() exige l'un des rôles [ADMIN] ; taille 1
Obtenu  : refus -> Non authentifié : Container.addAgent() exige l'un des rôles [ADMIN] ; taille 1
Attendu : refus 403 pour user1 sur removeAgent ; A toujours présent ; aucune ligne [LOG] pour cet appel
Obtenu  : refus -> Accès refusé (403) : Container.removeAgent() exige l'un des rôles [ADMIN] (utilisateur = user1, rôles = [USER])
[LOG] Container.findAgent() exécutée en 0,034 ms
          A toujours présent : true
```

### Lignes de tissage (`mvn clean compile`)

Quelques vraies lignes affichées par le plugin AspectJ pendant la compilation :

```text
Join point 'method-execution(ma.enset.model.Transaction ma.enset.model.Agent.getMaxTransaction())' in Type 'ma.enset.model.Agent' (Agent.java:98) advised by around advice from 'ma.enset.aspects.CacheAspect' (CacheAspect.java:25)
Join point 'method-execution(ma.enset.model.Transaction ma.enset.model.Agent.getMaxTransaction())' in Type 'ma.enset.model.Agent' (Agent.java:98) advised by around advice from 'ma.enset.aspects.LogAspect' (LogAspect.java:20)
Join point 'method-execution(ma.enset.model.Agent ma.enset.container.Container.removeAgent(java.lang.String))' in Type 'ma.enset.container.Container' (Container.java:51) advised by around advice from 'ma.enset.aspects.SecurityAspect' (SecurityAspect.java:20)
Join point 'method-execution(ma.enset.model.Agent ma.enset.container.Container.removeAgent(java.lang.String))' in Type 'ma.enset.container.Container' (Container.java:51) advised by around advice from 'ma.enset.aspects.LogAspect' (LogAspect.java:20)
Join point 'method-execution(void ma.enset.model.Agent.addTransaction(ma.enset.model.Transaction))' in Type 'ma.enset.model.Agent' (Agent.java:37) advised by afterReturning advice from 'ma.enset.aspects.CacheAspect' (CacheAspect.java:42)
```

---

## Tests

Les tests sont des **scénarios dans `ma.enset.Application`**, une méthode par test (pas de JUnit). Chaque test affiche `Attendu` puis `Obtenu`. Le conteneur étant un Singleton, chaque test qui l'utilise commence par `clear()`.

| Test | Pattern | Scénario | Attendu | Obtenu |
|---|---|---|---|---|
| **T1** | Builder | Transaction construite dans deux ordres d'appel ; sans `id` ; montant `-50` | `T1` et `T2` bien affichées ; refus `id obligatoire` ; refus `Montant invalide : -50.0` | ✅ `T1 \| 2026-11-20 \| VENTE \| 1500,00` ; refus : `Montant invalide : -50.0` |
| **T2** | Agent | Agent A avec 3 transactions ; agent Z vide | Affichage de A, max = `T3` (7000,00) ; refus `Aucune transaction pour l'agent Z` | ✅ max = `T3 \| 2026-11-22 \| VENTE \| 7000,00` ; refus : `Aucune transaction pour l'agent Z` |
| **T3** | Observer | B et C abonnés ; désabonnement ; double abonnement ; auto-abonnement | 2, puis 1, puis 1, puis 0 notification ; refus `Un agent ne peut pas s'abonner à lui-même` | ✅ 2, 1, 1, 0 notification ; refus : `Un agent ne peut pas s'abonner à lui-même` |
| **T4** | Strategy | Scoring, historique, défaut ; changement à l'exécution ; lambda d'alerte | Score de B = `2700,00` ; historique de C = 3 ; B change de stratégie ; 1 alerte chez D | ✅ score B = 2700,00 ; historique C = 3 ; historique B = 1 ; `[D][Alerte]` |
| **T5** | Container | Ajout, recherche, suppression, doublon | Taille 3 `[A, B, C]` ; `findAgent` ; taille 2 ; refus `Agent introuvable : X` ; refus doublon | ✅ taille 3 `[A, B, C]` puis 2 ; refus : `Agent introuvable : X` |
| **T6** | Singleton | `getInstance()` deux fois ; 10 threads ; 10 × 100 agents | `c1 == c2 : true` ; 1 instance ; taille = **1000** | ✅ `c1 == c2 : true` ; 1 instance ; taille 1000 |
| **T7** | Adapter | Sans afficheur ; HDMI ; VGA via adaptateur | Refus `Aucun afficheur branché` ; lignes `[HDMI]` puis `[VGA]` identiques | ✅ refus : `Aucun afficheur branché au conteneur` ; `[HDMI]` puis `[VGA]` |
| **T8** | Prototype | Clone d'un agent abonné avec stratégie `Scoring` | Copie distincte, 2 transactions, 0 abonné ; A = `1200,00`, A2 = `1000,00` | ✅ A = 1200,00 ; A2 = 1000,00 ; `A2 != A : true` ; 0 abonné |
| **T9** | @Log | Appels annotés ; exception | Une ligne `[LOG]` par méthode ; `[LOG] ... exception IllegalStateException` | ✅ `[LOG] Container.findAgent() exécutée en 0,038 ms` ; `[LOG] ... exception IllegalStateException` |
| **T10** | @Cachable | Appel 1, appel 2, ajout, autre agent | Calculé, puis trouvé dans le cache (même objet), cache vidé, B calculé séparément | ✅ `calculé puis mis en cache`, `trouvé dans le cache`, même objet : true ; max = T4 (9000,00) |
| **T11** | @SecuredBy (accès OK) | `root` puis `user1` | Les appels autorisés passent | ✅ trouvé = true ; A a 2 transactions ; `[HDMI] Conteneur d'agents : 1 agent(s)` |
| **T12** | @SecuredBy (refus) | Mauvais mot de passe ; sans login ; `user1` supprime | 3 refus ; `A` toujours présent ; pas de `[LOG]` pour l'appel refusé | ✅ refus : `Accès refusé (403)` ; `A toujours présent : true` |
| **X1** | Director | `vente` / `achat` ; montant 0 | Deux transactions correctes ; refus `Montant invalide : 0.0` | ✅ `V1 \| 2026-11-20 \| VENTE \| 1500,00` ; refus : `Montant invalide : 0.0` |
| **X2** | Factory | Création par nom ; nom inconnu | 3 stratégies ; score `1000,00` ; refus `Stratégie inconnue : XYZ` | ✅ `DefaultStrategy, ScoringStrategy, HistoryStrategy` ; 1000,00 ; refus : `Stratégie inconnue : XYZ` |

Toutes les paires **Attendu / Obtenu** ont été comparées : aucune ne diffère. Les lignes `[LOG]` et `[CACHE]` sont affichées par les aspects ; les durées changent à chaque exécution.

<details>
<summary>Sortie complète (<code>mvn -q clean compile exec:java</code>)</summary>

```text
=== T1 : Builder ===
Attendu : T1 | 2026-11-20 | VENTE | 1500,00 ; T2 | 2026-11-21 | ACHAT | 400,00
Obtenu  : T1 | 2026-11-20 | VENTE | 1500,00 ; T2 | 2026-11-21 | ACHAT | 400,00
Attendu : refus -> Transaction incomplète : id obligatoire
Obtenu  : refus -> Transaction incomplète : id obligatoire
Attendu : refus -> Montant invalide : -50.0 (il doit être strictement positif)
Obtenu  : refus -> Montant invalide : -50.0 (il doit être strictement positif)

=== T2 : Agent ===
[LOG] Agent.addTransaction() exécutée en 0,325 ms
[LOG] Agent.addTransaction() exécutée en 0,007 ms
[LOG] Agent.addTransaction() exécutée en 0,005 ms
Attendu : affichage de A (3 transactions), max = T3 | 2026-11-22 | VENTE | 7000,00
Obtenu  :
Agent A (3 transaction(s))
  - T1 | 2026-11-20 | VENTE | 1500,00
  - T2 | 2026-11-21 | ACHAT | 400,00
  - T3 | 2026-11-22 | VENTE | 7000,00
[CACHE] Agent.getMaxTransaction() sur Agent A : calculé puis mis en cache
[LOG] Agent.getMaxTransaction() exécutée en 3,296 ms
          max = T3 | 2026-11-22 | VENTE | 7000,00
Attendu : refus -> Aucune transaction pour l'agent Z
[LOG] Agent.getMaxTransaction() : exception IllegalStateException après 0,102 ms
Obtenu  : refus -> Aucune transaction pour l'agent Z

=== T3 : Observer ===
Attendu : 2 notifications (B et C)
Obtenu  :
[B] notification : A a ajouté T1 | 2026-11-20 | VENTE | 1500,00
[C] notification : A a ajouté T1 | 2026-11-20 | VENTE | 1500,00
[LOG] Agent.addTransaction() exécutée en 0,452 ms
Attendu : 1 notification (B)
Obtenu  :
[B] notification : A a ajouté T2 | 2026-11-21 | ACHAT | 400,00
[LOG] Agent.addTransaction() exécutée en 0,094 ms
Attendu : toujours 1 notification (double abonnement ignoré)
Obtenu  :
[B] notification : A a ajouté T3 | 2026-11-22 | VENTE | 7000,00
[LOG] Agent.addTransaction() exécutée en 0,092 ms
Attendu : 0 notification (personne n'est abonné à B)
Obtenu  :
[LOG] Agent.addTransaction() exécutée en 0,005 ms
          (aucune ligne ci-dessus) abonnés de B = 0
Attendu : refus -> Un agent ne peut pas s'abonner à lui-même
Obtenu  : refus -> Un agent ne peut pas s'abonner à lui-même

=== T4 : Strategy — changement à l'exécution ===
[B][Scoring] A : VENTE +1000,00 -> score = 1000,00
[C][Historique] A : V1 enregistrée (1 notification(s) en historique)
[D] notification : A a ajouté V1 | 2026-11-20 | VENTE | 1000,00
[LOG] Agent.addTransaction() exécutée en 6,840 ms
[B][Scoring] A : ACHAT -300,00 -> score = 700,00
[C][Historique] A : A1 enregistrée (2 notification(s) en historique)
[D] notification : A a ajouté A1 | 2026-11-21 | ACHAT | 300,00
[LOG] Agent.addTransaction() exécutée en 0,284 ms
[B][Scoring] A : VENTE +2000,00 -> score = 2700,00
[C][Historique] A : V2 enregistrée (3 notification(s) en historique)
[D] notification : A a ajouté V2 | 2026-11-22 | VENTE | 2000,00
[LOG] Agent.addTransaction() exécutée en 0,257 ms
Attendu : score de B = 2700,00 ; historique de C = 3 notifications ; D : 3 lignes par défaut
Obtenu  : score de B = 2700,00 ; historique de C = 3 notifications
[B][Historique] A : A2 enregistrée (1 notification(s) en historique)
[C][Historique] A : A2 enregistrée (4 notification(s) en historique)
[D] notification : A a ajouté A2 | 2026-11-23 | ACHAT | 500,00
[LOG] Agent.addTransaction() exécutée en 0,188 ms
Attendu : B enregistre 1 notification dans son nouvel historique ; l'ancien score reste 2700,00
Obtenu  : historique de B = 1 ; ancien score = 2700,00
Attendu : 1 alerte chez D (V3 = 8000)
Obtenu  :
[B][Historique] A : V3 enregistrée (2 notification(s) en historique)
[C][Historique] A : V3 enregistrée (5 notification(s) en historique)
[D][Alerte] gros montant chez A
[LOG] Agent.addTransaction() exécutée en 0,259 ms

=== T5 : Container ===
[Singleton] Instanciation du conteneur d'agents
Attendu : taille 3, noms [A, B, C]
Obtenu  : taille 3, noms [A, B, C]
Attendu : findAgent(B) = Agent B ; findAgent(X) = introuvable
[LOG] Container.findAgent() exécutée en 0,012 ms
[LOG] Container.findAgent() exécutée en 0,002 ms
Obtenu  : findAgent(B) = Agent B ; findAgent(X) = introuvable
[LOG] Container.removeAgent() exécutée en 0,009 ms
Attendu : taille 2 après suppression de C
Obtenu  : taille 2
Attendu : refus -> Agent introuvable : X ; taille 2
[LOG] Container.removeAgent() : exception IllegalArgumentException après 0,112 ms
Obtenu  : refus -> Agent introuvable : X ; taille 2
Attendu : refus -> Un agent nommé A existe déjà ; taille 2
Obtenu  : refus -> Un agent nommé A existe déjà ; taille 2

=== T6 : Singleton ===
Attendu : c1 == c2 : true ; message d'instanciation affiché une seule fois
Obtenu  : c1 == c2 : true
Attendu : l'agent ajouté avec c1 est trouvé avec c2 : true
[LOG] Container.findAgent() exécutée en 0,002 ms
Obtenu  : true
Attendu : 1 seule instance vue par 10 threads
Obtenu  : 1 instance(s)
Attendu : taille = 1000 (10 threads x 100 agents)
Obtenu  : taille = 1000
Note    : new Container() ne compile plus en dehors de la classe (constructeur privé).

=== T7 : Adapter ===
[LOG] Agent.addTransaction() exécutée en 0,030 ms
[LOG] Agent.addTransaction() exécutée en 0,008 ms
[LOG] Agent.addTransaction() exécutée en 0,007 ms
Attendu : refus -> Aucun afficheur branché au conteneur
[LOG] Container.showState() : exception IllegalStateException après 0,034 ms
Obtenu  : refus -> Aucun afficheur branché au conteneur
Attendu : lignes préfixées [HDMI], agents triés A puis B
Obtenu  :
[HDMI] Conteneur d'agents : 2 agent(s)
[HDMI] Agent A (2 transaction(s))
[HDMI]   - T1 | 2026-11-20 | VENTE | 1500,00
[HDMI]   - T2 | 2026-11-21 | ACHAT | 400,00
[HDMI] Agent B (1 transaction(s))
[HDMI]   - T3 | 2026-11-22 | VENTE | 7000,00
[LOG] Container.showState() exécutée en 0,890 ms
Attendu : les mêmes lignes préfixées [VGA] (Container inchangé)
Obtenu  :
[VGA] Conteneur d'agents : 2 agent(s)
[VGA] Agent A (2 transaction(s))
[VGA]   - T1 | 2026-11-20 | VENTE | 1500,00
[VGA]   - T2 | 2026-11-21 | ACHAT | 400,00
[VGA] Agent B (1 transaction(s))
[VGA]   - T3 | 2026-11-22 | VENTE | 7000,00
[LOG] Container.showState() exécutée en 0,599 ms

=== T8 : Prototype ===
[LOG] Agent.addTransaction() exécutée en 0,011 ms
[LOG] Agent.addTransaction() exécutée en 0,007 ms
[A][Scoring] B : VENTE +1000,00 -> score = 1000,00
[LOG] Agent.addTransaction() exécutée en 0,176 ms
Attendu : score de A = 1000,00
Obtenu  : score de A = 1000,00
Attendu : A2 != A ; 2 transactions ; score 1000,00 ; 0 abonné
Obtenu  : A2 != A : true ; 2 transactions ; score 1000,00 ; 0 abonné
[LOG] Agent.addTransaction() exécutée en 0,010 ms
Attendu : A garde 2 transactions ; C n'est pas notifié (aucune ligne ci-dessus)
Obtenu  : A a 2 transactions ; A2 a 3
[A][Scoring] B : VENTE +200,00 -> score = 1200,00
[LOG] Agent.addTransaction() exécutée en 0,113 ms
Attendu : score de A = 1200,00 ; score de A2 = 1000,00
Obtenu  : score de A = 1200,00 ; score de A2 = 1000,00

=== T9 : @Log ===
Attendu : une ligne [LOG] ... exécutée en x,xxx ms par méthode annotée (findAgent, 3 x addTransaction, getMaxTransaction)
Obtenu  :
[LOG] Container.findAgent() exécutée en 0,005 ms
[LOG] Agent.addTransaction() exécutée en 0,007 ms
[LOG] Agent.addTransaction() exécutée en 0,004 ms
[LOG] Agent.addTransaction() exécutée en 0,004 ms
[CACHE] Agent.getMaxTransaction() sur Agent A : calculé puis mis en cache
[LOG] Agent.getMaxTransaction() exécutée en 0,070 ms
          max = T3 | 2026-11-22 | VENTE | 7000,00
Attendu : [LOG] Agent.getMaxTransaction() : exception IllegalStateException après x,xxx ms, puis le refus
Obtenu  :
[LOG] Agent.getMaxTransaction() : exception IllegalStateException après 0,043 ms
          refus -> Aucune transaction pour l'agent Z

=== T10 : @Cachable ===
[LOG] Agent.addTransaction() exécutée en 0,005 ms
[LOG] Agent.addTransaction() exécutée en 0,004 ms
[LOG] Agent.addTransaction() exécutée en 0,004 ms
Attendu : 1er appel calculé -> T3
[CACHE] Agent.getMaxTransaction() sur Agent A : calculé puis mis en cache
[LOG] Agent.getMaxTransaction() exécutée en 0,056 ms
Obtenu  : T3 | 2026-11-22 | VENTE | 7000,00
Attendu : 2e appel trouvé dans le cache -> T3, même objet : true
[CACHE] Agent.getMaxTransaction() sur Agent A : trouvé dans le cache
[LOG] Agent.getMaxTransaction() exécutée en 0,158 ms
Obtenu  : T3 | 2026-11-22 | VENTE | 7000,00, même objet : true
Attendu : cache vidé pour Agent A ; 3e appel calculé -> T4 | 2026-11-23 | VENTE | 9000,00
[CACHE] cache vidé pour Agent A (nouvelle transaction)
[LOG] Agent.addTransaction() exécutée en 0,106 ms
[CACHE] Agent.getMaxTransaction() sur Agent A : calculé puis mis en cache
[LOG] Agent.getMaxTransaction() exécutée en 0,064 ms
Obtenu  : T4 | 2026-11-23 | VENTE | 9000,00
[LOG] Agent.addTransaction() exécutée en 0,006 ms
Attendu : le 1er appel de B est calculé (B n'utilise pas le cache de A)
[CACHE] Agent.getMaxTransaction() sur Agent B : calculé puis mis en cache
[LOG] Agent.getMaxTransaction() exécutée en 0,068 ms
Obtenu  : T5 | 2026-11-24 | ACHAT | 300,00

=== T11 : Sécurité — accès autorisés ===
Attendu : root (ADMIN, USER) : addAgent, addTransaction, findAgent, removeAgent passent
[LOG] Agent.addTransaction() exécutée en 0,005 ms
[LOG] Container.findAgent() exécutée en 0,002 ms
[LOG] Container.removeAgent() exécutée en 0,003 ms
Obtenu  : agent A ajouté, 1 transaction, trouvé = true, B ajouté puis supprimé, taille = 1
Attendu : user1 (USER) : findAgent, addTransaction, showState passent
[LOG] Container.findAgent() exécutée en 0,002 ms
[LOG] Agent.addTransaction() exécutée en 0,005 ms
Obtenu  : trouvé = true, A a 2 transactions ; état :
[HDMI] Conteneur d'agents : 1 agent(s)
[HDMI] Agent A (2 transaction(s))
[HDMI]   - T1 | 2026-11-20 | VENTE | 1500,00
[HDMI]   - T2 | 2026-11-21 | ACHAT | 400,00
[LOG] Container.showState() exécutée en 0,196 ms

=== T12 : Sécurité — accès refusés, état inchangé ===
Attendu : refus -> Authentification refusée : identifiants incorrects
Obtenu  : refus -> Authentification refusée : identifiants incorrects
Attendu : refus -> Non authentifié : Container.addAgent() exige l'un des rôles [ADMIN] ; taille 1
Obtenu  : refus -> Non authentifié : Container.addAgent() exige l'un des rôles [ADMIN] ; taille 1
Attendu : refus 403 pour user1 sur removeAgent ; A toujours présent ; aucune ligne [LOG] pour cet appel
Obtenu  : refus -> Accès refusé (403) : Container.removeAgent() exige l'un des rôles [ADMIN] (utilisateur = user1, rôles = [USER])
[LOG] Container.findAgent() exécutée en 0,002 ms
          A toujours présent : true

=== X1 : Director ===
Attendu : V1 | 2026-11-20 | VENTE | 1500,00 ; A1 | 2026-11-21 | ACHAT | 400,00
Obtenu  : V1 | 2026-11-20 | VENTE | 1500,00 ; A1 | 2026-11-21 | ACHAT | 400,00
Attendu : refus -> Montant invalide : 0.0 (il doit être strictement positif)
Obtenu  : refus -> Montant invalide : 0.0 (il doit être strictement positif)

=== X2 : Factory ===
Attendu : DefaultStrategy, ScoringStrategy, HistoryStrategy
Obtenu  : DefaultStrategy, ScoringStrategy, HistoryStrategy
[B][Scoring] A : VENTE +1000,00 -> score = 1000,00
[LOG] Agent.addTransaction() exécutée en 0,133 ms
Attendu : B (stratégie créée par la factory) a un score de 1000,00
Obtenu  : 1000,00
Attendu : refus -> Stratégie inconnue : XYZ
Obtenu  : refus -> Stratégie inconnue : XYZ
```

</details>

---

## Décisions de conception

L'énoncé ne précise pas tout. Ce qu'il définit est codé pour de vrai ; pour le reste, on prend une décision simple.

| Point | Décision | Raison |
|---|---|---|
| Champs obligatoires d'une transaction | `id`, `date`, `type` obligatoires ; `montant` > 0 sinon `IllegalStateException` | Refuser une transaction incomplète dès `build()` |
| Transaction modifiable ? | Non : champs `final`, pas de setters | Elle est partagée entre agents et gardée dans le cache |
| Builder différent de la vidéo | Le builder garde ses champs, `build()` appelle un constructeur privé | Immutabilité de `Transaction` |
| Sens du solde | `VENTE` → `+ montant` ; `ACHAT` → `- montant` | Le signe vient du type |
| S'abonner à soi-même | Refusé (`IllegalArgumentException`) | Éviter une notification qui boucle sur soi |
| Abonnement en double | Ignoré | Une seule notification par abonné |
| `getMaxTransaction()` sans transaction | `IllegalStateException` | Pas de valeur à retourner |
| Ajouter un nom déjà présent | Refusé | Le `HashMap` écraserait l'ancien agent sans rien dire |
| Nom absent (suppression / recherche) | Suppression refusée ; recherche → `Optional.empty()` | Distinguer l'erreur de l'absence normale |
| Ordre d'affichage du conteneur | Trié par nom | Un `HashMap` n'a pas d'ordre |
| Création du Singleton | Bloc statique, au chargement de la classe | Pas besoin de `synchronized` sur `getInstance()` |
| Conteneur et threads | Méthodes `synchronized` | Le `HashMap` partagé est une zone critique |
| Copie d'un agent | Copie **profonde** (liste, stratégie) ; abonnés remis à zéro | La copie superficielle partagerait la même liste |
| Cache | Une entrée par (agent, méthode, arguments), `IdentityHashMap` ; vidé à chaque nouvelle transaction | Deux agents ne partagent jamais leur cache ; pas d'ancien maximum |
| Pointcuts | `execution(* *(..)) && ...` | Éviter le double advice (`call` + `execution`) |
| Ordre des aspects | Sécurité → Log → Cache → méthode | Un appel refusé n'est ni journalisé ni mis en cache |
| Utilisateurs | En mémoire : `root` et `user1` | Démo ; mots de passe en clair (en vrai : hash) |
| Utilisateur courant | `static volatile` | Lu par plusieurs threads (T6) |
| Journalisation | `println` ; durée avec `System.nanoTime()` | Simple et lisible |
| Montants | `String.format(Locale.FRANCE, "%.2f", montant)` → `1500,00` | L'énoncé ne donne pas de devise |

## Notions clés

| Notion | En une phrase | Où dans le projet |
|---|---|---|
| **Familles de patterns** | **Création** (fabriquer des objets), **structure** (assembler des classes), **comportement** (faire collaborer des objets) | Builder, Singleton, Prototype, Factory / Adapter / Observer, Strategy |
| **Builder** | Construire un objet pas à pas avec des appels enchaînés, puis `build()` | `Transaction.TransactionBuilder` |
| **Director** | Une classe qui connaît les recettes de construction courantes | `TransactionDirector` |
| **Singleton** | Une seule instance : constructeur privé + `getInstance()` | `Container` |
| **Autres Singletons** | Création au premier appel (exige `synchronized`), double vérification, classe interne « holder », `enum` | Cités ; non codés |
| **Zone critique** | Données communes lues, modifiées puis écrites par plusieurs threads : des mises à jour se perdent | `HashMap` du `Container` (T6) |
| **`synchronized`** | Un seul thread à la fois dans la méthode (ou le bloc) ; les autres attendent, d'où un coût | Méthodes de `Container` |
| **Prototype** | Créer un objet en copiant un exemplaire existant avec `clone()` | `Agent.clone()` |
| **Copie superficielle / profonde** | Superficielle : les objets composés restent partagés ; profonde : ils sont copiés aussi | `Agent.clone()` copie la liste et la stratégie |
| **Adapter objet / de classe** | Objet : contient l'ancien afficheur (composition) ; de classe : hérite de lui | `VgaAdapter` (objet) |
| **Observer en mode push** | L'événement transporte déjà les données (nom + transaction) | `TransactionEvent`, `Agent.notifyObservers` |
| **Strategy** | Changer l'algorithme à l'exécution derrière une interface | `NotificationStrategy` |
| **Factory** | Créer un objet à partir d'un nom | `StrategyFactory` |
| **AOP / aspect** | Ajouter journal, cache et sécurité sans toucher à la logique métier | `LogAspect`, `CacheAspect`, `SecurityAspect` |

---

## Lancer le projet

```bash
mvn -q clean compile exec:java                      # tous les tests, dans l'ordre
mvn -q clean compile exec:java -Dexec.args="T3"     # un seul test
```

Toujours passer par **Maven** : le bouton Run normal d'IntelliJ compile avec `javac`, et les aspects ne sont alors pas tissés. Après un changement dans un aspect, utiliser `clean`.
