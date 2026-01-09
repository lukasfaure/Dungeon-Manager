# ROADMAP — Projet Dungeon Manager

> Ce document décrit la vision globale du projet et le découpage en sprints  
> (1 jour = 1 sprint).  
> Il est maintenu à jour tout au long de la CodingWeek afin de rendre visible  
> l’organisation du travail, les priorités et l’avancement du projet.

---

## 1. Vision du projet

- **Objectif général**  
  Concevoir un jeu de gestion et de simulation de donjon jouable en interface
  terminal (TUI) et Web, mettant en œuvre la programmation orientée objet,
  une architecture modulaire inspirée MVC, des patrons de conception
  (Strategy, Observer, etc.) et un moteur de simulation testable.

- **Public cible / utilisateur**  
  Joueur souhaitant concevoir, tester et optimiser un donjon face à des vagues
  de héros contrôlés par une IA.

- **Résultat attendu en fin de semaine**  
  - Application jouable (éditeur + simulation)
  - Deux interfaces fonctionnelles (TUI et Web)
  - Tests unitaires sur le moteur
  - Documentation complète
  - Vidéo de démonstration scénarisée

---

## 2. Conventions

- **Statuts des tâches**
  - `TODO`  : à faire
  - `DOING` : en cours
  - `DONE`  : terminé

- **Sprints**
  - `SPRINT_PLANNING_DAY_1` à `SPRINT_PLANNING_DAY_5` (1 sprint = 1 jour)


---

## 3. Backlog global

| ID   | User story / Tâche                                              | Sprint cible | Priorité | État |
|------|------------------------------------------------------------------|--------------|----------|------|
| US1  | Comprendre le sujet et définir le périmètre MVP                  | DAY_1        | Haute    | DONE |
| US2  | Définir l’architecture globale et le modèle de domaine           | DAY_1        | Haute    | DONE |
| US3  | Mettre en place le dépôt Git et l’organisation du projet          | DAY_1        | Haute    | DONE |
| US4  | Implémenter la grille du donjon                                   | DAY_2        | Haute    | DONE |
| US5  | Implémenter les cases (murs, pièges, entrée, trésor)              | DAY_2        | Haute    | DONE |
| US6  | Implémenter le héros et ses déplacements                          | DAY_2        | Haute    | DONE |
| US7  | Implémenter la stratégie IA “plus court chemin”                   | DAY_2        | Haute    | DONE |
| US8  | Appliquer les effets des cases (dégâts, victoire/défaite)        | DAY_2        | Haute    | DONE |
| US9  | Écrire les premiers tests unitaires du moteur                     | DAY_2        | Haute    | DONE |
| US9b | Implémenter les services métier (Move, Combat, Budget)           | DAY_2 | Haute | DONE |
| US9c | Structurer la boucle de simulation du moteur                     | DAY_2 | Haute | DONE |
| US9d | Initialiser le module Web (API + DTO + structure)                | DAY_2 | Moyenne | DONE |
| US10 | Implémenter la deuxième stratégie IA                              | DAY_3        | Moyenne  | DONE |
| US11 | Calculer et afficher le score de fin de vague                     | DAY_3        | Moyenne  | DONE |
| US12 | Sauvegarder et charger un donjon                                  | DAY_3        | Moyenne  | DONE |
| US13 | Implémenter l’interface terminal (éditeur + simulation)           | DAY_3        | Haute    | DONE |
| US14 | Implémenter l’interface Web                                       | DAY_4        | Haute    | DONE |
| US15 | Synchronisation modèle ↔ vues (Observer ou équivalent)            | DAY_4        | Moyenne  | DONE |
| US16 | Ajouter des fonctionnalités optionnelles (si temps)              | DAY_4        | Basse    | DONE |
| US17 | Stabilisation, refactoring et nettoyage du code                   | DAY_5        | Haute    | DONE |
| US18 | Finalisation de la documentation                                  | DAY_5        | Haute    | DONE |
| US19 | Préparation de la vidéo de démonstration                           | DAY_5        | Haute    | DONE |

---

## 4. Vue par sprint

### Sprint DAY_1 — Compréhension et conception

- **Objectif**  
  Comprendre le sujet, définir le MVP et poser les bases du projet.

- **User stories ciblées**  
  `US1`, `US2`, `US3`

- **Critères de succès**
  - Architecture définie
  - Dépôt Git structuré
  - README et documentation initiale présents

---

### Sprint DAY_2 — Moteur et simulation

- **Objectif**  
  Implémenter le cœur du jeu : modèle, simulation et première IA.

- **User stories ciblées**  
  `US4`, `US5`, `US6`, `US7`, `US8`, `US9`

- **Critères de succès**
  - Simulation minimale fonctionnelle
  - Déplacement d’un héros dans le donjon
  - Application des dégâts
  - Tests unitaires verts

---

### Sprint DAY_3 — Gameplay et persistance

- **Objectif**  
  Enrichir le gameplay et rendre l’application utilisable.

- **User stories ciblées**  
  `US10`, `US11`, `US12`, `US13`

- **Critères de succès**
  - Deux stratégies IA distinctes
  - Score calculé et affiché
  - Interface terminal jouable
  - Donjon sauvegardable et rechargeable

---

### Sprint DAY_4 — Interface Web et enrichissements

- **Objectif**  
  Finaliser l’expérience utilisateur et améliorer la qualité globale.

- **User stories ciblées**  
  `US14`, `US15`, `US16`

- **Critères de succès**
  - Interface Web fonctionnelle
  - Synchronisation modèle / vue
  - Code stable et lisible

---

### Sprint DAY_5 — Stabilisation et démonstration

- **Objectif**  
  Finaliser le projet et préparer la soutenance.

- **User stories ciblées**  
  `US17`, `US18`, `US19`

- **Critères de succès**
  - Code nettoyé et testé
  - Documentation complète
  - Vidéo de démonstration prête
  - Projet prêt à être présenté

---

## 5. Dette technique et améliorations futures

- Ajouter une troisième stratégie d’IA
- Améliorer l’ergonomie des interfaces
- Ajouter davantage de tests (cas limites)
- Optimiser les algorithmes de pathfinding
- Ajouter des statistiques avancées sur les vagues


Cette roadmap présente une vision globale et évolutive du projet.
L’état des user stories (TODO / DOING / DONE) reflète une intention de progression à un instant donné et peut évoluer en fonction des choix techniques, des contraintes rencontrées et des arbitrages effectués pendant les sprints.
Certaines fonctionnalités ont pu être développées en avance, différemment ou en dehors du périmètre initialement prévu.