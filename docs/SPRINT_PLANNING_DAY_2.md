
# SPRINT PLANNING DAY 2

**Projet :** Dungeon Manager  
**Sprint :** Day 2  
**Date :** 06-01-2026  
**Équipe :** Groupe 02  

---

## 🎯 Objectif du sprint

Mettre en place le **cœur fonctionnel du jeu** :
- première version du moteur de simulation,
- première stratégie d’IA,
- premiers tests unitaires.
- Continuer à documenter les décisions importantes (ADR, IA_USAGE)

À la fin de la journée, une **simulation simple mais fonctionnelle** doit être démontrable (sans UI avancée).

---

## 🧩 Périmètre du sprint

Ce sprint se concentre exclusivement sur le **module `core`** :
- aucune logique UI,
- aucune persistance avancée,
- priorité à la testabilité.

---

## 📌 User stories et tâches

### US4 — Modèle de donjon
**En tant que système**, je peux représenter un donjon sous forme de grille contenant des cases et des entités.

- [ ] Implémenter `Dungeon`
- [ ] Implémenter `Grid`
- [ ] Implémenter `Cell`
- [ ] Implémenter `Position`
- [ ] Gestion des bornes de la grille

---

### US5 — Cases du donjon

**En tant que système**, je peux représenter différents types de cases.

- [ ] Implémenter `Tile` (abstraction)
- [ ] Implémenter `FloorTile`
- [ ] Implémenter `WallTile`
- [ ] Implémenter `TrapTile`
- [ ] Implémenter `EntryTile` et `TreasureTile`
- [ ] Définir les propriétés bloquantes / traversables

---


### US6 — Simulation minimale

**En tant que système**, je peux simuler le déplacement d’un héros tour par tour.

- [ ] Implémenter une boucle de simulation simple
- [ ] Déplacement du héros vers une case voisine valide
- [ ] Application des effets de case
- [ ] Condition d’arrêt :
  - héros mort
  - trésor atteint

---

### US7 — IA : plus court chemin

**En tant que joueur**, je peux utiliser une IA qui choisit le plus court chemin vers le trésor.

- [ ] Créer l’interface de stratégie d’IA
- [ ] Implémenter la stratégie “plus court chemin” (BFS)
- [ ] Intégrer la stratégie dans la simulation

---
### US8 — Effets des cases via Visitor (dégâts, victoire / défaite)

**En tant que système**, je peux appliquer les effets d’une case lorsqu’un héros y entre en utilisant le patron de conception Visitor, afin de mettre à jour l’état du héros et de déterminer les conditions de fin de vague.

- [ ] Définir l’interface `TileVisitor`
- [ ] Implémenter `accept(TileVisitor)` sur les différentes cases
- [ ] Implémenter un `DamageVisitor`
- [ ] Appliquer le visitor lorsqu’un héros entre sur une case
- [ ] Mettre à jour les points de vie du héros via le visitor
- [ ] Détecter la mort du héros (PV ≤ 0)
- [ ] Détecter l’atteinte du trésor (condition de défaite du donjon)


### US9 — Tests unitaires (core)

**En tant que développeur**, je peux valider le comportement du moteur via des tests unitaires.

- [ ] Test de déplacement simple
- [ ] Test d’application des dégâts
- [ ] Test de mort du héros
- [ ] Test de chemin le plus court sur une petite grille

---

## ⚙️ Organisation du travail

- Développement par **branches de fonctionnalités**
- Merge Requests obligatoires pour intégrer sur `main`
- Revues rapides entre membres de l’équipe
- Commits fréquents et explicites

---

## 🚨 Risques identifiés

- Sur-conception du modèle
- Algorithme d’IA trop complexe pour le MVP
- Couplage excessif entre simulation et entités

---

## 📦 Livrable attendu en fin de Day 2

- Moteur `core` fonctionnel
- Simulation minimale jouable
- IA “plus court chemin” opérationnelle
- Premiers tests unitaires verts
- Code prêt à être enrichi lors des prochains sprints


Ce sprint planning définit des objectifs prévisionnels et non des engagements stricts.
Au cours du sprint, certaines tâches prévues ont pu être réévaluées, reportées ou abandonnées au profit d’autres travaux jugés plus prioritaires (stabilisation, intégration, corrections imprévues, améliorations transverses).
Les réalisations effectives sont détaillées dans la Sprint Retrospective correspondante.