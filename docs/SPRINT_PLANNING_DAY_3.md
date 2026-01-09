# SPRINT PLANNING — DAY 3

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

## 📌 Périmètre du sprint

Ce sprint se concentre sur :
- la finalisation de la **boucle de jeu**,
- l’intégration complète entre **TUI et moteur core**,
- l’amélioration de l’IA existante,
- la mise en place des retours utilisateur (affichage, messages).

L’interface Web est **hors périmètre principal** de ce sprint (travail préparatoire uniquement).

---

## 📋 User Stories ciblées

| ID   | User Story / Tâche                                         | Priorité | État |
|------|-------------------------------------------------------------|----------|------|
| US6  | Implémenter le héros et ses déplacements complets(vague)            | Haute    | DOING |
| US8  | Appliquer les effets des cases (dégâts, victoire/défaite)   | Haute    | TODO |
| US11 | Calculer et afficher le score de fin de vague                | Moyenne  | TODO |
| US12 | Sauvegarder et charger un donjon                                 | Moyenne  | TODO |
| US13 | Implémenter l’interface terminal jouable                     | Haute    | TODO |


---

## 🧩 Tâches techniques prévues

### 🔁 Boucle de jeu
- Finaliser la logique de **début / déroulement / fin de vague**
- Gérer correctement :
  - mort des héros,
  - arrivée au trésor,
  - arrêt de la simulation
- Orchestration via `WaveEditorService` / `WaveManager` et `GameFacade`

### 🧠 Intelligence artificielle
- Stabiliser la stratégie **BFS** (`BfsStrategy`)
- Implémenter une deuxième stratégie (ex. `DijkstraStrategy` / `SafestPathStrategy`)
- Sélection dynamique de la stratégie au lancement d’une vague

### 🖥️ Interface Terminal (TUI)
- Finaliser les commandes :
  - édition (place, remove, show)
  - lancement de la simulation
- Améliorer le rendu ASCII :
  - affichage de la grille,
  - position du héros,
  - monstres et tuiles
- Affichage des messages :
  - dégâts,
  - événements importants,
  - fin de vague

### 🧪 Tests
- Compléter les tests unitaires sur :
  - la simulation complète,
  - les stratégies d’IA,
  - les conditions de fin de jeu
- Vérifier que tous les tests du module `core` passent

---

## ✅ Critères de succès du sprint

Le sprint est considéré comme réussi si :
- une **simulation complète** peut être lancée depuis le TUI ;
- le héros se déplace automatiquement selon une stratégie IA ;
- les effets des tuiles et les combats sont visibles ;
- une fin de vague est détectée et affichée ;
- un score est calculé et affiché ;
- le moteur reste totalement testable indépendamment du TUI.

---

## ⚠️ Risques identifiés

- Complexité de la boucle de simulation (conditions d’arrêt multiples)
- Ajustements nécessaires entre moteur et TUI
- Risque de dérive si trop de fonctionnalités optionnelles sont ajoutées

---

## 🧭 Stratégie d’atténuation

- Priorité absolue à la **jouabilité TUI**
- Refus des fonctionnalités non essentielles avant que la boucle de jeu soit stable
- Tests unitaires utilisés comme filet de sécurité lors des refactors

---

## 🧠 Notes

Ce sprint marque le passage :
- d’un moteur techniquement solide,
- à un **jeu réellement observable et jouable**.

Il conditionne la réussite des sprints suivants (Web, enrichissements, démonstration).

---


Ce sprint planning définit des objectifs prévisionnels et non des engagements stricts.
Au cours du sprint, certaines tâches prévues ont pu être réévaluées, reportées ou abandonnées au profit d’autres travaux jugés plus prioritaires (stabilisation, intégration, corrections imprévues, améliorations transverses).
Les réalisations effectives sont détaillées dans la Sprint Retrospective correspondante.
