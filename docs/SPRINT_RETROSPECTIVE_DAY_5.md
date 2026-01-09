# 🧠 Sprint Retrospective – Day 5

**Projet : Dungeon Manager**  
**Sprint : Day 5**  
**Équipe : Groupe 02 – TELECOM Nancy**  
**Date :** 09-01-2026

---

## 🎯 Objectifs du jour

Les objectifs principaux de cette dernière journée étaient :

- Stabiliser définitivement le projet (core, TUI, Web)
- Vérifier la cohérence globale du gameplay et des règles
- Finaliser la documentation de rendu
- Préparer une démonstration claire et fluide du projet
- S’assurer que le projet est prêt pour une soutenance / évaluation

---

## ✅ Ce qui a été accompli

### 🧩 Stabilisation & Core

- **Stabilisation complète du flow de jeu**
  - Vérification du cycle complet : édition → lancement de vague → fin → score
  - Suppression de comportements incohérents ou états intermédiaires invalides
  - Validation finale des conditions de victoire et de défaite

- **Robustesse du moteur**
  - Nettoyage de cas limites (vagues vides, états incohérents, erreurs silencieuses)
  - Renforcement de la logique centrale sans ajout de nouvelles fonctionnalités risquées
  - Consolidation de la séparation Core / Interfaces

---

### 🧠 IA & Gameplay

- **Validation finale des stratégies d’IA**
  - Vérification du bon fonctionnement des deux stratégies (BFS / Dijkstra)
  - Comportements cohérents observés sur différentes grilles
  - Dijkstra exploite effectivement une notion de coût, se distinguant clairement de BFS

- **Équilibrage et lisibilité**
  - Ajustement du comportement global pour une démonstration compréhensible
  - Vérification de la cohérence entre déplacements, dégâts, morts et score

---

### 🖥️ Interfaces (TUI & Web)

- **Interface Terminal (TUI)**
  - Vérification finale de l’ergonomie et du flow utilisateur
  - Commandes essentielles fonctionnelles et stables
  - Affichage clair du budget, du score et des résultats de vague

- **Interface Web**
  - Stabilisation de l’affichage (grille, zoom, vue 3D)
  - Vérification de la cohérence des données affichées avec le moteur
  - Interface confirmée comme support principal de démonstration visuelle

---

### 🧪 Qualité, Tests & Intégration

- **Tests**
  - Exécution complète de la suite de tests (`mvn test`)
  - Correction des derniers tests fragiles ou trop dépendants du contexte
  - Validation de la cohérence entre règles métier et tests

- **Intégration**
  - Vérification que le projet se build et se lance sans friction
  - Nettoyage final du bruit console
  - Suppression de code mort ou obsolète

---

### 📚 Documentation & Rendu

- **Finalisation de la documentation**
  - Relecture et cohérence du README
  - Vérification de l’alignement entre :
    - roadmap,
    - sprint plannings,
    - sprint retrospectives,
    - journal d’usage de l’IA
  - Clarification des choix techniques et des périmètres fonctionnels

- **Préparation de la démonstration**
  - Définition d’un fil conducteur clair pour la vidéo
  - Sélection des scénarios représentatifs du gameplay
  - Vérification que chaque fonctionnalité montrée est stable et compréhensible

---

## ⚠️ Difficultés rencontrées

- **Temps limité en fin de projet**
  - Arbitrages nécessaires entre ajout de fonctionnalités et stabilisation
- **Complexité de la cohérence globale**
  - Toute modification impacte Core, TUI, Web et tests
- **Fatigue liée à l’intensité de la semaine**
  - Nécessité de rester rigoureux malgré la pression de fin de projet

---

## 🧠 Leçons apprises

- La stabilisation est une **phase à part entière**, souvent sous-estimée
- Une bonne architecture facilite grandement les ajustements de dernière minute
- Documenter au fil de l’eau évite une dette documentaire en fin de projet
- Une démonstration claire vaut mieux qu’un grand nombre de fonctionnalités instables

---

## 💪 Conclusion

Cette dernière journée a permis de **consolider l’ensemble du travail réalisé durant la CodingWeek**.

Le projet est désormais :
- stable,
- cohérent,
- démontrable,
- et correctement documenté.

L’équipe a su maintenir une démarche agile jusqu’au bout, en privilégiant :
- la qualité,
- la robustesse,
- et la clarté du rendu final.

➡️ **Dungeon Manager est prêt pour sa démonstration et son évaluation finale.**
