# SPRINT PLANNING — DAY 4

**Projet :** Dungeon Manager  
**Sprint :** Day 4  
**Date :** 08-01-2026  
**Équipe :** Groupe 02  

---

## 🎯 Objectif du sprint

Stabiliser et finaliser une **version de démonstration** complète du projet :

- assurer une exécution fluide **de bout en bout** (TUI + Web),
- consolider la qualité (tests, correctifs, nettoyage),
- finaliser la documentation de rendu (README, ADR, UML, rétrospectives).

À la fin de la journée, l’équipe doit pouvoir :
- lancer le projet sans friction (build + run),
- démontrer une vague complète avec IA (BFS/Dijkstra),
- afficher budget + score correctement sur TUI et Web,
- présenter une documentation claire et cohérente.

---

## 📌 Périmètre du sprint

Ce sprint se concentre sur :
- la **stabilisation** et la robustesse (moins de nouvelles features),
- l’interface **Web** (affichage complet : budget, score, rendu),
- la consolidation de la **documentation**.

Le core est considéré comme fonctionnel : seules des corrections ciblées sont prévues.

---

## 📋 User Stories ciblées

| ID   | User Story / Tâche                                                  | Priorité | État |
|------|----------------------------------------------------------------------|----------|------|
| US11 | Afficher le score et le budget de manière claire (TUI + Web)         | Haute    | TODO |
| US10 | Stabiliser l’IA Dijkstra (coût des pièges + tests)                   | Haute    | TODO |
| US9d | Finaliser l’interface Web (accueil, textures, zoom, vue 3D, HUD)     | Moyenne  | TODO |
| US17 | Nettoyer / réduire le bruit console (tests + core)                   | Moyenne  | TODO |
| US18 | Finaliser la documentation (README, ADR, UML, rétrospectives Day 3)  | Haute    | TODO |

---

## 🧩 Tâches techniques prévues

### 🧠 IA (BFS / Dijkstra)
- Vérifier que Dijkstra se distingue réellement de BFS :
  - prise en compte explicite d’un **coût** (ex : pièges)
- Ajouter / stabiliser des tests :
  - le chemin évite les pièges si le coût est élevé
  - cohérence des résultats sur des donjons simples
- Documenter le choix IA et ses limites

### 🖥️ TUI (Terminal)
- Stabiliser l’UX :
  - commandes essentielles accessibles et documentées (`help`)
  - affichage clair :
    - budget
    - score
    - fin de vague (succès/échec)
- Vérifier que l’affichage du score ne dépend pas d’un ordre fragile de commandes

### 🌐 Web
- Consolider l’interface Web :
  - page d’accueil complète,
  - textures, zoom, vue 3D stables,
  - affichage du budget (HUD),
  - affichage du score (HUD ou écran de fin)
- Vérifier cohérence des données affichées (même source que core)

### 🧪 Tests / Robustesse
- Vérifier que `mvn test` passe partout
- Ajouter des tests simples “smoke” :
  - score calculable à tout moment
  - commandes TUI critiques ne crashent pas
- Réduire le bruit console dans les tests (capture stdout ou suppression prints)

### 📚 Documentation & rendu
- Mise à jour finale du `README.md` :
  - lancement TUI/Web
  - fonctionnalités réellement présentes
- Mise à jour ADR si de nouvelles décisions ont été prises (score, Dijkstra, Web rendu)
- Vérifier cohérence des docs :
  - SPRINT_PLANNING / RETROSPECTIVE
  - IA_USAGE
  - UML (si nécessaire)

---

## ✅ Critères de succès du sprint

Le sprint est considéré comme réussi si :
- le projet build et se lance facilement (`mvn clean package`, puis `mvn -pl tui -am exec:java` ou `mvn -pl web -am exec:java`) ;
- une vague complète est démontrable (TUI ou Web) ;
- le budget et le score sont visibles et cohérents ;
- BFS et Dijkstra sont utilisables et différenciés ;
- les tests passent sans erreur ;
- la documentation est complète, propre et cohérente pour le jury.

---

## ⚠️ Risques identifiés

- Risque de “feature creep” (ajouter trop de nouveautés au lieu de stabiliser)
- Web : risque d’instabilité (rendu 3D / zoom) ou incohérences d’affichage
- IA Dijkstra : risque de comportement trop proche de BFS si le coût n’est pas bien exploité
- Temps limité pour documenter proprement (README/ADR/UML) en fin de sprint

---

## 🧭 Stratégie d’atténuation

- Priorité à la stabilité et à la démo : “moins mais mieux”
- Ajouter des tests ciblés pour sécuriser Dijkstra + score
- Documentation mise à jour au fil de l’eau (pas à la fin)

---


Ce sprint planning définit des objectifs prévisionnels et non des engagements stricts.
Au cours du sprint, certaines tâches prévues ont pu être réévaluées, reportées ou abandonnées au profit d’autres travaux jugés plus prioritaires (stabilisation, intégration, corrections imprévues, améliorations transverses).
Les réalisations effectives sont détaillées dans la Sprint Retrospective correspondante.
