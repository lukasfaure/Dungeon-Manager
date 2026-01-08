# ADR-001 — Architecture globale et choix structurants

## Statut
Accepté 

## Contexte
Le projet *Dungeon Manager* (CodingWeek) impose :
- deux interfaces : une interface terminal (TUI) et une interface Web (HTML/CSS/JavaScript avec un serveur Java) ;
- un **moteur métier partagé** entre les deux interfaces ;
- aucune logique métier dans les couches UI ;
- des **tests unitaires** sur le moteur (`core`) ;
- une documentation claire des décisions structurantes.

Le projet étant développé sur une durée courte, l’architecture doit rester :
- simple à implémenter,
- testable,
- extensible,
- lisible pour l’équipe et le jury.

## Décisions

### 1) Architecture générale

Nous adoptons une architecture modulaire de type MVC (inspiration) via un projet Maven multi-modules.
Le projet est structuré en modules Maven indépendants (`core`, `tui`, `web`) afin de garantir une séparation stricte entre moteur métier et interfaces:


- `core`  
  Contient l’ensemble de la logique métier :
  - modèle de domaine (`Dungeon`, `Grid`, `Cell`, `Tile`, `Hero`, `Monster`, etc.) ;
  - règles de jeu ;
  - édition du donjon ;
  - simulation et IA ;
  - calcul du score ;
  - persistance.

- `tui`  
  Interface terminal :
  - rendu ASCII ;
  - lecture et parsing des commandes ;
  - appels au moteur `core` uniquement.

- `web`  
  Interface Web :
  - serveur HTTP (SparkJava) ;
  - API REST ;
  - ressources statiques (HTML/CSS/JS) ;
  - appels au moteur `core` uniquement.
  - Les échanges Web se font exclusivement via des DTO (JSON), les entités du core ne sont jamais exposées directement.


Cette séparation garantit :
- l’absence de duplication de logique métier ;
- la cohérence fonctionnelle entre TUI et Web ;
- la testabilité du moteur indépendamment des interfaces.

---

### 2) Point d’entrée du moteur (GRASP Controller)
Le module `core` expose un point d’entrée unique : `GameFacade`.

Responsabilités de `GameFacade` :
- fournir un **point d’accès unique** aux couches UI ;
- orchestrer les cas d’usage (édition du donjon, lancement d’une vague, sauvegarde et chargement) ;
- déléguer l’exécution à des services spécialisés (`DungeonEditorService`, `WaveSimulator`, `DungeonRepository`, etc.).

Ce choix suit le principe **GRASP Controller** : les interfaces ne manipulent pas directement le modèle de domaine.

---

### 3) Modèle de domaine (vue d’ensemble)
Le domaine est structuré autour des concepts suivants :
- `Dungeon`, `Grid`, `Cell`
- `Tile` et implémentations concrètes (`FloorTile`, `WallTile`, `TrapTile`, etc.)
- `Hero`
- `Monster`

Chaque `Cell` contient :
- exactement une `Tile` ;
- au plus un occupant de type `Occupant` (héros) ;
- zéro ou plusieurs `Monster` (monstres empilables).

Ce choix simplifie la gestion des déplacements des héros tout en autorisant des comportements plus riches via l’empilement des monstres.

- La taille de la grille est fixée à 32×32 afin de simplifier les règles, l’IA et le rendu UI.

---

### 4) Application des effets des tuiles via Visitor
L’application des effets liés aux tuiles est réalisée via le pattern **Visitor**.

Décision :
- chaque `Tile` expose une méthode `accept(TileEffectVisitor visitor, Occupant occupant, Cell cell)` ;
- `TileEffectVisitor` définit une méthode `visit(...)` pour chaque type concret de `Tile` (`FloorTile`, `TrapTile`, `WallTile`, etc.) ;
- lors de la simulation, `WaveSimulator` déclenche l’application des effets en appelant `tile.accept(visitor, hero, cell)`.

Objectifs :
- éviter l’utilisation de conditions (`if` / `switch`) dans la simulation ;
- centraliser les règles d’interaction “entrée sur une case” ;
- conserver des classes `Tile` simples et cohérentes.

---

### 5) Services métier et règles
Les règles sont encapsulées dans des services dédiés :
- `DungeonEditorService` : placement et retrait de `Tile`, validations et gestion du budget d’édition.
- `PlacementValidator` : validation des contraintes (hors grille, tuiles spéciales, budget insuffisant, etc.).
- Le calcul du score est volontairement isolé dans un service dédié (`ScoreService`).
- Le moteur de simulation (`WaveManager`) ne fait que produire des données factuelles
(`WaveResult`), sans logique de scoring.


Ces composants correspondent au principe **GRASP Pure Fabrication** afin d’améliorer la cohésion et la testabilité.

---

### 6) Simulation et IA
Le déplacement des héros repose sur le pattern **Strategy** :
- `MoveStrategy` (interface) ;
- `ShortestPathStrategy` ;
- `SafestPathStrategy`.

Notre version implémente deux stratégies effectives :
- une stratégie BFS (distance minimale),
- une stratégie Dijkstra (coût minimal, ex. pièges).

Ces stratégies sont interchangeables sans modifier la simulation,
conformément au pattern **Strategy**.


La simulation est portée par `WaveSimulator` :
- boucle de tours ;
- application des effets via `TileEffectVisitor` ;
- résolution des interactions (ex. combat avec des `Monster`) ;
- détection des conditions d’arrêt.

Cette organisation permet l’ajout de nouvelles stratégies sans modification du moteur de simulation.

---

### 7) Mise à jour des interfaces via Observer
Les interfaces (TUI et Web) doivent refléter l’état courant du jeu (déplacement des héros, dégâts, mort, fin de vague) tout en respectant la contrainte **“aucune logique métier dans l’UI”** et un **moteur `core` indépendant**.

Décision :
- le module `core` prévoit un mécanisme d’événements de jeu basé sur le pattern **Observer**, destiné à notifier les interfaces des changements d'état du moteur.
- le moteur (`GameFacade`, `WaveSimulator`) joue le rôle de **Subject** (Observable) ;
- les couches UI (TUI, Web) jouent le rôle d’**Observers** ;
- le `core` publie des événements métier (ex. `HeroMoved`, `HeroDamaged`, `HeroDied`, `WaveEnded`) sans dépendre des classes d’UI.

Objectifs :
- découpler totalement `core` des interfaces (faible couplage) ;
- permettre plusieurs vues simultanées (TUI + Web) ;
- faciliter l’ajout d’une nouvelle interface sans modifier le moteur.

Conséquences :
- le moteur devient la source unique de vérité ;
- les interfaces se contentent d’observer et d’afficher ;
- une légère complexité supplémentaire est introduite, mais reste localisée.

---

### 8) Usage de Singletons
Les classes suivantes sont implémentées sous forme de Singleton :
- `Dungeon` : représente le donjon courant ;
- `GameFacade` : point d’accès unique au moteur pour les interfaces.

Motivations :
- le jeu manipule un état global unique (un donjon actif à un instant donné) ;
- simplification de l’intégration entre TUI, Web et moteur.

Contraintes :
- les Singletons ne doivent pas contenir de logique métier complexe ;
- l’état doit pouvoir être réinitialisé ou remplacé (chargement, tests).

---

### 9) Persistance
La persistance est isolée derrière :
- l’interface `DungeonRepository` ;
- l’implémentation `JsonDungeonRepository`.

Le format JSON est retenu pour sa simplicité, sa lisibilité et sa compatibilité avec l’interface Web.

---
### 10) Commandes TUI via le pattern Command
Le module `tui` implémente les actions utilisateur (ex. `show`, `place`, `remove`, `addmonster`, `quit`) via le pattern **Command**.

Décision :
- chaque commande utilisateur est représentée par une classe dédiée implémentant l’interface `Command` ;
- `CommandParser` transforme une ligne saisie en instance de `Command` ;
- `TuiController` exécute la commande via `Command.execute()` ;
- les commandes appellent le moteur uniquement via `GameFacade` (aucune logique métier dans le module `tui`).

Objectifs :
- éviter un `switch` centralisé qui grossit au fil des fonctionnalités ;
- faciliter l’ajout de nouvelles commandes sans modifier la boucle principale ;
- améliorer la lisibilité (une responsabilité par classe) ;
- maintenir un couplage faible entre l’interface terminal et le moteur.

Conséquence :
- l’ajout d’une commande se fait par ajout d’une nouvelle classe (ex. `PlaceCommand`) et l’enregistrement correspondant dans `CommandParser`.

Certaines commandes (ex. show, score) sont non mutantes et ne déclenchent
pas automatiquement de re-rendu.


### 11) Principes et patterns retenus
- **GRASP**
  - Controller : `GameFacade`
  - Information Expert : `Dungeon`, `Grid`, `Cell`
  - Low Coupling / High Cohesion : séparation stricte `core` / UI
  - Creator :
    - `HeroCreator` : un creator par type de héros (Factory Method)
    - `TileCreator` : factory centralisée pour les tuiles (objets passifs)
    - `MonsterCreator` : factory centralisée pour les monstres
  - Pure Fabrication : `WaveSimulator`, `PlacementValidator`, `JsonDungeonRepository`

- **Design Patterns**
  - Facade : `GameFacade`
  - Strategy : `MoveStrategy`
  - Factory : création de `Tile` et d’entités
  - Visitor : `TileEffectVisitor`
  - Singleton : `Dungeon`, `GameFacade`
  - Observer : notification des changements d’état du moteur vers TUI et Web


---

## Alternatives envisagées

### A) Architecture Hexagonale / Clean Architecture
Avantages :
- séparation stricte des responsabilités.

Inconvénients :
- complexité et surcoût incompatibles avec la durée du projet.

Option non retenue.

### B) Application des effets sans Visitor
Avantages :
- implémentation directe.

Inconvénients :
- logique dispersée ;
- conditions multiples dans la simulation.

Option non retenue.

---

## Conséquences

### Positives
- moteur métier unique, testable et réutilisable ;
- interfaces simples, sans logique métier ;
- extensibilité maîtrisée (nouvelles IA, nouvelles tuiles) ;
- règles d’interaction centralisées.

### Négatives / points de vigilance
- Visitor : ajout d’un nouveau type de `Tile` implique une mise à jour du visitor ;
- Singleton : attention à la gestion de l’état lors des tests.

---

## Liens
- Règles : `docs/RULES.md`
- Diagramme de classes : `docs/uml/class-diagram.puml`

## Date
DAY 2




