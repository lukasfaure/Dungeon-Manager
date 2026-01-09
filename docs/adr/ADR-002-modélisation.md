# ADR-002 — Modélisation du problème et représentation du domaine

## Statut
Accepté

## Contexte
Le projet *Dungeon Manager* consiste à modéliser un jeu de gestion et de simulation
basé sur un donjon représenté par une grille 2D.

Le système doit permettre :
- la représentation d’un donjon (structure, cases, types de terrain) ;
- la présence d’entités (héros, monstres) ;
- l’édition du donjon sous contraintes (budget, règles) ;
- la simulation du déplacement et des interactions.

La modélisation doit être :
- simple à comprendre ;
- extensible (ajout de nouvelles tuiles, effets, IA) ;
- indépendante des interfaces (TUI / Web).

---

## Problème à représenter
Le problème métier peut être résumé ainsi :

> Un donjon est une grille fixe composée de cases.  
> Chaque case possède un type de terrain (tuile) et peut contenir des entités.  
> Des règles distinctes s’appliquent selon que l’on édite le donjon ou que l’on simule son fonctionnement.

Il est donc nécessaire de distinguer clairement :
- l’état du monde ;
- les règles d’édition ;
- les règles de simulation.

---

## Décisions

### 1) Représentation du donjon comme un monde discret
Le donjon est modélisé comme une grille 2D discrète :
- grille carrée (NxN), initialisée en **8×8** et redimensionnable (pas de 2, min 4×4) ;
- coordonnées entières via `Position (x, y)` ;
- accès aux cases par leurs coordonnées.

Ce choix permet :
- une navigation simple (haut / bas / gauche / droite) ;
- l’utilisation d’algorithmes de pathfinding simples (BFS) ;
- une cohérence parfaite entre les interfaces TUI et Web.

---

### 2) Dungeon comme agrégat racine
`Dungeon` est l’agrégat principal du domaine.

Il contient :
- une `Grid` ;
- une position d’entrée (`entry`) ;
- une position de trésor (`treasure`).

Responsabilités de `Dungeon` :
- garantir la cohérence globale du monde ;
- exposer la structure du donjon ;
- ne contenir aucune règle d’édition ou de simulation.

Les règles sont volontairement déléguées à des services spécialisés.

---

### 3) Grid et Cell : séparation structure / contenu
- `Grid` représente la **structure spatiale** (largeur, hauteur, accès aux cellules).
- `Cell` représente le **contenu d’une case**.

Une `Cell` contient :
- exactement une `Tile` ;
- au plus un occupant de type `Occupant` (héros) ;
- au plus un `Monster` (monstre sur la case).

Ce choix permet :
- une gestion simple du déplacement du héros ;
- des combats via la présence de monstres sur certaines cases ;
- une évolution future sans remise en cause du modèle.

---

### 4) Tile comme abstraction du terrain
Les types de terrain sont modélisés par :
- une interface `Tile` ;
- des implémentations concrètes (`FloorTile`, `WallTile`, `TrapTile`,
  `EntryTile`, `TreasureTile`, etc.).

Une `Tile` décrit :
- sa traversabilité (`isWalkable()`) ;
- son coût d’édition (`cost()`) ;
- ses effets potentiels (appliqués via un Visitor).

Décision importante :
- la représentation graphique (textures, couleurs, UI Web) reste une responsabilité des interfaces ;
- le `core` expose des identifiants stables (ex. `TileType`, `MonsterType`) et des symboles ASCII utiles pour la TUI.

---

### 5) Entités : héros et monstres
Les entités mobiles sont séparées du terrain :
- `Hero` représente l’agent contrôlé par l’IA ;
- `Monster` représente des entités hostiles ou passives.

Points clés :
- un monstre maximum par cellule (implémentation actuelle) ;
- le héros est unique par cellule ;
- les entités n’ont aucune connaissance directe des interfaces utilisateur.

---

### 6) Séparation édition / simulation
Le problème métier distingue explicitement deux phases :

**Édition**
- placement et retrait de tuiles ;
- contraintes de budget ;
- validations structurelles.

→ gérées par `DungeonEditorService`.

**Simulation**
- déplacement du héros ;
- application des effets des tuiles ;
- interactions avec les monstres.

→ gérées par des services dédiés (`WaveEditorService` / `WaveSimulationService`, stratégies d’IA).

Cette séparation évite :
- la pollution du modèle par des règles contextuelles ;
- les dépendances croisées entre phases d’exécution.

---

### 7) IA comme problème de décision locale
Le déplacement du héros est modélisé comme un problème de décision :
- état courant (`Position`) ;
- objectif (`Treasure`) ;
- contraintes (grille, tuiles non traversables).

Décision :
- l’algorithme de déplacement est abstrait via une Strategy (`MoveStrategy`) ;
- la V1 utilise une stratégie de plus court chemin (BFS) ;
- des stratégies futures pourront être ajoutées sans modifier le reste du modèle.

Contrairement à BFS, certaines stratégies (ex. Dijkstra) tiennent compte
d’un coût associé aux tuiles (ex. pièges), permettant une prise de décision
différente du simple plus court chemin.


---
### 8) Résultat de vague et score

La fin d’une vague produit un résultat métier factuel (`WaveResult`) contenant :
- nombre de héros engagés,
- nombre de héros éliminés,
- nombre de points d’exploration,
- atteinte ou non du trésor.

Le calcul du score est effectué séparément par un service dédié (`ScoreService`),
afin de ne pas polluer la simulation par des règles d’évaluation.


## Alternatives envisagées

### A) Donjon comme simple tableau de symboles
**Avantages :**
- implémentation rapide.

**Inconvénients :**
- modèle peu extensible ;
- logique métier mélangée à la représentation ;
- difficilement testable.

Option rejetée.

---

### B) Entités totalement intégrées aux cellules (sans abstraction)
**Avantages :**
- moins de classes.

**Inconvénients :**
- modèle rigide ;
- difficulté à faire évoluer les comportements.

Option rejetée.

---

## Conséquences

### Positives
- modèle clair et lisible ;
- facilité d’évolution (nouvelles tuiles, monstres, IA) ;
- tests unitaires possibles sur chaque concept ;
- découplage fort entre domaine et interfaces.

### Points de vigilance
- discipline nécessaire pour ne pas réintroduire des règles d’édition
  directement dans le modèle ;
- la taille initiale (8×8) et les règles de redimensionnement doivent rester cohérentes entre moteur et interfaces.

---

## Liens
- ADR-001 : Architecture globale
- UML : `docs/uml/class-diagram.puml`
- Règles du jeu : `docs/RULES.md`

## Date
DAY 2
