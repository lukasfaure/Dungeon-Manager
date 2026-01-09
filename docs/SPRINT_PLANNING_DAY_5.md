# Sprint Planning – Day 5

## 🎯 Objectif du jour
Stabiliser le jeu, finaliser l’intégration **core / tui / web**, et produire une **vidéo de présentation claire et impactante** du projet Dungeon Manager.

---

## 📌 Priorités principales

### 1. Stabilisation Core
- Correction finale des erreurs de compilation/tests.
- Vérification IA (Dijkstra), vagues et règles de victoire/défaite.
- Validation du score et des resets.

### 2. IA & Gameplay
- IA héros stable et cohérente sur différentes grilles.
- Vérification du flow complet d’une partie (édition → vague → fin).

### 3. Intégration Web
- Vérifier le lien backend ↔ frontend.
- Tester les overlays victoire/défaite, sons et musique.
- Validation du resize de la grille.

### 4. Sauvegarde & Persistance
- Tester sauvegarde / chargement en conditions réelles.
- Vérifier la cohérence du donjon, des vagues et du score après chargement.

### 5. TUI
- Vérifier les commandes essentielles.
- S’assurer que le TUI reste utilisable pour la démonstration.

---

## 🎬 Vidéo de présentation
- Définir le scénario de la vidéo :
  - Présentation rapide du concept
  - Démo de l’édition du donjon
  - Lancement d’une vague
  - IA en action
  - Victoire / défaite + score
- Enregistrer la vidéo (web en priorité).
- Ajouter une narration ou des textes courts si nécessaire.
- Vérifier la durée et la lisibilité.

---

## 🧪 Tests & Qualité
- `mvn clean test` OK.
- Test manuel d’une partie complète.
- Vérification audio/vidéo sur navigateur.

---

## 📦 Livrables attendus
- Build stable (core + tui + web).
- Jeu jouable du début à la fin.
- Vidéo de présentation prête à être rendue.
- Tag Git de fin de journée.

---

## ⚠️ Hors scope
- Nouvelles features majeures.
- Refactorings non critiques.


Ce sprint planning définit des objectifs prévisionnels et non des engagements stricts.
Au cours du sprint, certaines tâches prévues ont pu être réévaluées, reportées ou abandonnées au profit d’autres travaux jugés plus prioritaires (stabilisation, intégration, corrections imprévues, améliorations transverses).
Les réalisations effectives sont détaillées dans la Sprint Retrospective correspondante.