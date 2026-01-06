# SPRINT RETROSPECTIVE — DAY 2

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

## ✅ Ce qui a bien fonctionné

### 🔧 Implémentation du moteur (core)

- Finalisation du **modèle de domaine** :
  - `Dungeon`, `Grid`, `Cell`, `Position`
  - `Tile` et implémentations (`Floor`, `Wall`, `Trap`, `Entry`, `Treasure`)
  - `Hero`, `Monster` et hiérarchie associée
- Mise en place claire des **Factories** :
  - `HeroCreator`
  - `TileCreator`
  - `MonsterCreator`
- Implémentation de services métier clés :
  - `DungeonEditorService`
  - `MoveManager`
  - `CombatManager`
  - `BudgetManager`

### 🔁 Boucle de jeu

- Avancement significatif de la **boucle de simulation** :
  - déplacement des héros,
  - application des effets,
  - gestion des combats,
  - prise en compte du budget et des contraintes.
- Séparation claire entre :
  - **édition** du donjon,
  - **simulation** du comportement des héros.

  Ces éléments constituent une boucle de simulation **encore incomplète**, mais suffisamment structurée pour être étendue lors du prochain sprint.


### 🧪 Tests

- Mise en place de **tests unitaires complets** pour :
  - le modèle (`Cell`, `Grid`, `Dungeon`),
  - les entités (`Hero`, `Monster`),
  - les factories,
  - les services métier (`MoveManager`, `CombatManager`, `BudgetManager`).
- Tous les tests du module `core` passent avec Maven.
- Validation du bon découplage UI / moteur via les tests.

### 🌐 Interface Web

- Démarrage du module `web` :
  - mise en place du serveur (SparkJava),
  - premiers endpoints REST,
  - structuration API / DTO.
- Alignement clair avec l’architecture définie (pas d’exposition directe du core).

### 📚 Documentation

- Rédaction et consolidation :
  - **ADR-001** (architecture globale),
  - **ADR-002** (modélisation du domaine),
  - mise à jour du README (tests, lancement).
- Journal d’usage de l’IA enrichi (`IA_USAGE.md`).

---

## ⚠️ Difficultés rencontrées

- Ajustements nécessaires suite à l’évolution du modèle (constructeurs, factories, tests cassés)
- Confusion temporaire entre :
  - responsabilité des entités,
  - responsabilité des services
- Temps passé sur la configuration Maven / environnement (JAVA_HOME, mvn, mvnw)
- Nécessité de réaligner les tests après certaines décisions architecturales

---

## 🛠️ Solutions et ajustements

- Décision claire de :
  - centraliser les règles dans des **services métier**,
  - garder les entités simples et passives.
- Simplification volontaire de certaines signatures pour garantir la testabilité
- Mise à jour systématique des tests après chaque refactor structurant
- Discipline renforcée sur les responsabilités (SRP / GRASP)
- Utilisation de branches dédiées et merges réguliers avec `main`

---

## 📚 Apprentissages du sprint

- Une architecture propre facilite fortement :
  - les tests,
  - les refactors,
  - l’ajout de nouvelles fonctionnalités.
- Les services métier sont essentiels pour éviter un modèle “God Object”
- Les tests unitaires sont un excellent filet de sécurité lors des refactors
- L’ADR est un vrai outil d’alignement d’équipe, pas juste de la documentation
- Le démarrage du Web est beaucoup plus simple quand le core est solide

---

## 🧠 Ressenti global

Sprint dense mais très productif.    
L’équipe est en confiance pour attaquer :
- l’IA avancée,
- l’enrichissement de la simulation,
- l’interface Web plus complète,
- et la finalisation de l’expérience de jeu.

Bien que le jeu ne soit pas encore entièrement jouable, l’architecture et le moteur sont désormais suffisamment solides pour accélérer le développement fonctionnel.

---

## 🔜 Prochaines priorités (Day 3)

- Finaliser le moteur de jeu pour avoir un jeu dans le terminal fonctionnel
- Finaliser la simulation des vagues
- Améliorer les stratégies d’IA
- Enrichir l’interface Web (visualisation dynamique)
- Ajouter des mécaniques optionnelles (types de héros, améliorations)
- Renforcer la documentation utilisateur
