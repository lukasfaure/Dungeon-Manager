# SPRINT RETROSPECTIVE — DAY 3

**Projet :** Dungeon Manager  
**Sprint :** Day 3  
**Date :** 07-01-2026  
**Équipe :** Groupe 02  

---

## 🎯 Objectif du sprint

Rendre le jeu **jouable en interface terminal (TUI)** en s’appuyant sur le moteur
mis en place lors des sprints précédents, et **compléter la boucle de simulation**
(déplacements, combats, fin de vague, score).

À la fin de la journée, le joueur doit pouvoir :
- éditer un donjon simple,
- lancer une vague,
- observer une simulation complète dans le terminal,
- obtenir un résultat clair (victoire / défaite / score).

---

## ✅ Ce qui a bien fonctionné

### 🔁 Gestion des vagues (core)

- Finalisation de l’implémentation des **vagues** :
  - file d’attente des héros,
  - spawn séquentiel sur l’entrée,
  - déroulement des tours (déplacements / combats / suppression des morts),
  - arrêt cohérent lorsque le trésor est atteint.
- Le `WaveManager` reste centré sur la **simulation**, avec collecte des statistiques nécessaires au score.

### 🧠 IA (BFS + Dijkstra)

- Implémentation d’une deuxième stratégie d’IA : **Dijkstra**.
- Préparation du moteur pour supporter plusieurs stratégies (BFS vs Dijkstra) selon les besoins.
- Dijkstra permet d’aller au-delà de “distance minimale” et ouvre la voie à une optimisation par coût (ex : pièges).

### 🧮 Score

- Mise en place d’un système de **score** et affichage dans les interfaces.
- Bonne séparation des responsabilités :
  - `WaveResult` : résultat brut de la vague,
  - `ScoreService` : calcul pur,
  - `WaveSummary` : résultat + score pour l’affichage.
- Le score est visible et exploitable dans la démonstration.

### 🖥️ TUI (Terminal) — quasi finalisé

- Terminal **quasi terminé** :
  - gestion des commandes et du flow global finalisée,
  - affichage stable de l’état du jeu,
  - intégration du score dans la TUI.
- La TUI est maintenant suffisante pour une démonstration complète du jeu.

### 🌐 Web — gros progrès visuels et UX

- Mise en place d’une **page d’accueil**.
- Ajout d’éléments visuels forts :
  - **textures**,
  - **zoom**,
  - **vue 3D**,
  - affichage du **budget**.
- La version Web devient un vrai support de démonstration (plus lisible et attractive).

---

## ⚠️ Difficultés rencontrées

- Intégration score ↔ interfaces : besoin de clarifier rapidement “qui fait quoi” (core / services / UI).
- Petits frottements liés aux tests et à la compilation (packages, signatures), réglés au fil de l’eau.
- Bruit en sortie console lors de l’exécution des tests (prints), sans bloquer la progression.
- IA Dijkstra : nécessité de bien différencier “plus court chemin” (BFS) et “coût minimal” (Dijkstra) pour rester cohérent et justifiable.

---

## 🛠️ Solutions et ajustements

- Maintien de la séparation stricte :
  - simulation (WaveManager) ≠ score (ScoreService) ≠ affichage (TUI/Web).
- Ajout d’un point d’entrée clair pour récupérer le score depuis le core (via service/facade).
- Ajustements rapides côté UI pour intégrer le score sans déplacer de logique métier.
- IA : maintien d’une approche “Strategy” pour faciliter l’échange BFS/Dijkstra sans refactor lourd.

---

## 📚 Apprentissages du sprint

- Une fonctionnalité “simple” (score) implique souvent :
  - un contrat de données (`WaveResult`),
  - un service pur (`ScoreService`),
  - une adaptation UI propre.
- L’aspect démonstration compte : les améliorations Web (textures/zoom/3D) augmentent fortement la lisibilité du projet.
- Un terminal robuste reste un excellent outil de debug et de validation de la logique core.
- Avoir deux IA met en évidence la nécessité d’avoir des tests clairs et des règles métier explicites (coût, danger, objectifs).

---

## 🧠 Ressenti global

Journée très productive :  
le cœur du jeu (vagues) est terminé, le score est fonctionnel et affiché, l’IA Dijkstra est implémentée, et les interfaces ont énormément progressé.

Le projet est maintenant **proche d’une version finale démontrable**, avec :
- un terminal quasi complet,
- un web beaucoup plus abouti visuellement,
- un core stable et cohérent,
- deux stratégies d’IA prêtes à être montrées.

---

## 🔜 Prochaines priorités (Day 4 / Suite)

- Stabiliser la démonstration de bout en bout (scénario simple, reproductible).
- Nettoyer les sorties console (réduire le bruit en tests / logs).
- Finaliser les détails TUI (aide, messages, UX).
- Continuer l’intégration Web (interactions, rafraîchissement dynamique, score complet).
- Exploiter Dijkstra avec des coûts (ex : pièges) et renforcer les tests IA.
- Renforcer documentation finale (README, ADR, guide de démo, IA_USAGE).
