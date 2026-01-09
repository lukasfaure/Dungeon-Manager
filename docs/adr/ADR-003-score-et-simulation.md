# ADR-003 — Calcul du score et séparation Simulation / Évaluation

**Statut :** Accepté  
**Date :** 07-01-2026  
**Projet :** Dungeon Manager — CodingWeek 2026  

---

## 🧭 Contexte

Le jeu *Dungeon Manager* repose sur une **simulation de vagues de héros** traversant un donjon.  
À la fin (ou pendant) d’une vague, il est nécessaire de :

- mesurer la performance de la défense du donjon,
- fournir un **score** au joueur,
- afficher ce score dans différentes interfaces (TUI, Web).

Plusieurs événements de la simulation peuvent influencer ce score :
- nombre de héros engagés,
- nombre de héros éliminés,
- exploration du donjon,
- atteinte ou non du trésor.

Une question architecturale centrale s’est posée :

> **Où doit être calculé le score, sans détériorer la clarté et la testabilité du moteur ?**

---

## ❓ Problème

Le score :
- dépend du déroulement de la simulation,
- mais **n’est pas une règle physique du monde simulé**.

Intégrer le calcul du score directement dans :
- le `WaveManager`,
- le `Dungeon`,
- ou les interfaces utilisateur,

aurait introduit :
- un mélange des responsabilités,
- un couplage fort entre simulation et affichage,
- une difficulté à faire évoluer la formule de score.

---

## ✅ Décision

Nous avons décidé de **séparer strictement** la simulation de l’évaluation.

### 1️⃣ Simulation de la vague

La simulation est gérée exclusivement par le moteur métier :

- `WaveManager`
- `CombatManager`
- `MoveManager`
- stratégies d’IA (BFS, Dijkstra)

Le moteur **ne calcule aucun score**.

Il produit uniquement un **résultat factuel** de la vague sous la forme d’un objet :

```java
WaveResult
```

Ce résultat contient :
- le nombre de héros engagés,
- le nombre de héros éliminés,
- le nombre de points d’exploration,
- l’indication de l’atteinte du trésor.

### 2️⃣ Évaluation de la vague (score)

Le calcul du score est effectué par un service dédié :

```java
ScoreService
```

Ce service :
- reçoit un WaveResult,
- applique une formule de calcul indépendante,
- retourne un score numérique.

Le score est ensuite regroupé avec le résultat brut dans un objet de sortie :

```java
WaveSummary
```
Cet objet est utilisé uniquement pour l’affichage dans les interfaces (TUI / Web).

## 🏗️ Architecture retenue

Simulation (core)
   |
   v
WaveResult  --->  ScoreService  --->  score
                          |
                          v
                    WaveSummary
                          |
                          v
                    Interfaces (TUI / Web)

## 🔄 Alternatives envisagées

❌ Calculer le score dans WaveManager
- Mélange simulation / évaluation
- Violation du principe de responsabilité unique (SRP)
- Difficulté à modifier la formule sans impacter la simulation

❌ Stocker le score dans Dungeon
- Le score n’est pas un état du monde
- Risque de persistance involontaire
- Couplage artificiel avec la modélisation du donjon

❌ Calculer le score côté UI
- Duplication de logique entre TUI et Web
- Impossible à tester correctement
- Violation de la séparation core / UI

## 🎯 Conséquences
### ✅ Avantages

- Architecture plus claire et modulaire
- Simulation indépendante des règles d’évaluation
- Score facilement ajustable ou remplaçable
- Testabilité renforcée :
    - tests unitaires sur ScoreService,
    - tests indépendants sur la simulation
- Interfaces simples et passives

### ⚠️ Inconvénients

- Légère augmentation du nombre de classes
- Nécessité de passer par un objet intermédiaire (WaveResult)

Ces inconvénients sont jugés acceptables au regard des bénéfices architecturaux.

## 📌 Justification pédagogique (CodingWeek)

Cette décision illustre :
- l’application du principe SRP,
- la distinction entre modèle du monde et évaluation du gameplay,
- une architecture extensible et défendable devant un jury.

Elle permet également d’envisager facilement :
- plusieurs formules de score,
- des modes de jeu alternatifs,
- des comparaisons de stratégies d’IA.

## 🔗 ADR liés

- ADR-001 — Architecture globale
- ADR-002 — Modélisation du domaine
