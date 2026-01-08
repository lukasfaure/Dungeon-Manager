# 🧠 Sprint Retrospective – Day 4

**Projet : Dungeon Manager**  
**Sprint : Day 4**  
**Équipe : Groupe 02 – TELECOM Nancy**  
**Date :** 08-01-2026

---

## 🎯 Objectifs du jour

Les objectifs principaux de cette journée étaient :

- Finaliser la gestion des vagues et sécuriser le gameplay
- Éviter les situations de jeu bloquées (soft-lock)
- Stabiliser le système de score
- Améliorer fortement l’expérience utilisateur côté Web
- Avancer sur la persistance de l’état du jeu

---

## ✅ Ce qui a été accompli

### 🧩 Gameplay & Core

- **Sécurisation du lancement des vagues**
  - Ajout d’une vérification de connectivité entre l’entrée et le trésor
  - Une vague ne peut plus être lancée si le trésor est inaccessible
  - Message clair affiché au joueur en cas de blocage

- **Gel du donjon pendant une vague**
  - Introduction d’un état global du jeu (`EDITING` / `WAVE_RUNNING`)
  - Interdiction de modifier le donjon (tiles, monstres, murs) pendant une vague
  - Réactivation de l’édition uniquement entre les vagues

- **Deuxième IA basée sur Dijkstra**
  - Implémentation et intégration d’une IA alternative pour les héros
  - Meilleure anticipation des chemins et déplacements

- **Correction du bug du score**
  - Résolution des conflits liés au calcul du score
  - Séparation claire entre résultat de vague et score global
  - Stabilisation des tests unitaires liés au scoring

---

### 💾 Persistance

- **Ajout du système de sauvegarde**
  - Sauvegarde de l’état du donjon
  - Sauvegarde de la progression (vagues, score, placement)
  - Base saine pour chargement/reprise ultérieure

---

### 🌐 Web & Expérience utilisateur

- **Avancées majeures sur l’interface Web**
  - Ajout de la musique d’ambiance
  - Intégration d’effets sonores (actions, événements)
  - Amélioration de l’immersion globale

- **Resize dynamique de la grille**
  - Adaptation correcte de l’affichage lors des changements de taille
  - Meilleure compatibilité avec différentes résolutions

- **Améliorations visuelles**
  - Textures stabilisées
  - Zoom fonctionnel
  - Vue 3D plus fluide et cohérente

---

## 🧪 Qualité & Tests

- Ajout et correction de tests unitaires liés :
  - aux phases du jeu
  - au lancement de vague
  - à la connectivité entrée → trésor
- Résolution de nombreux conflits issus de merges complexes
- Nettoyage du code après rebase

---

## ⚠️ Difficultés rencontrées

- **Conflits Git complexes**
  - Notamment sur `WaveManager` et le score
  - Erreurs de compilation dues à des résidus de merge
- **Propagation des changements**
  - Les modifications de phase ont impacté Core, TUI et tests
- **Temps passé sur le débogage**
  - Beaucoup d’erreurs peu explicites (illegal start of expression, etc.)

---

## 🧠 Leçons apprises

- Toujours nettoyer intégralement un fichier après résolution de conflit
- Centraliser la gestion des états globaux du jeu (GameFacade)
- Les règles de gameplay doivent être validées **au moment critique** (ex : lancement de vague), pas à chaque action
- Une bonne séparation Core / UI / Web facilite les évolutions

---

## 🔜 Axes d’amélioration / Suite du projet

- Ajouter des actions spéciales (événements spectaculaires)
- Intégrer des animations / vidéos lors d’événements clés
- Enrichir encore l’IA et l’équilibrage
- Polir l’UX Web (feedback visuel, transitions, overlays)

---

## 💪 Conclusion

Cette journée a marqué un **gros cap de stabilisation** du projet.  
Le jeu est désormais plus robuste, plus juste pour le joueur, et bien plus immersif côté Web.

Malgré des difficultés techniques importantes, l’équipe a su :
- diagnostiquer,
- corriger,
- et solidifier l’architecture existante.

➡️ Le projet est prêt à accueillir des fonctionnalités plus ambitieuses.

