# 🏰 Dungeon Manager — CodingWeek 2026

> *Vous n’êtes pas le héros.  
> Vous êtes le seigneur du donjon.*

---

## 📌 Présentation

**Dungeon Manager** est un jeu de gestion et de simulation développé dans le cadre de la  
**CodingWeek 2026 (TELECOM Nancy)**.

Le joueur conçoit et défend un donjon représenté par une grille, en y plaçant des éléments
(murs, pièges, monstres…), puis lance des **vagues de héros** (PNJ) cherchant à atteindre le trésor.

L’objectif est de **protéger le trésor** tout en **maximisant un score**, calculé à partir du
déroulement de la simulation.

Le projet met l’accent sur :
- une **architecture modulaire et testable**,
- une modélisation **orientée objet claire**,
- l’usage raisonné de **patrons de conception**,
- une **séparation stricte** entre moteur et interfaces,
- une **utilisation critique et documentée des assistants d’IA**.

---

## 🎮 Fonctionnalités

### ✅ Fonctionnalités principales (MVP)

- Édition d’un donjon sous forme de **grille**
- Placement et suppression d’éléments :
  - murs (bloquants),
  - pièges (infligent des dégâts),
  - monstres
- Gestion d’un **budget de construction**
- Simulation complète de **vagues de héros**
- Déroulement **tour par tour**
- Trois stratégies d’IA disponibles :
  - **plus court chemin** (`bfs`, Web : "Chasse du Labyrinthe"),
  - **chemin le moins dangereux** (`dijkstra`, Web : "Marche des Ombres", basé sur un coût),
  - **safest** (`safest`, Web : "Chemin du Templier", pièges + menace des monstres)
- Calcul et affichage d’un **score de vague** :
  - héros éliminés,
  - coût de construction,
  - bonus si le trésor est protégé / pénalité si atteint
- Sauvegarde et chargement du donjon (format **JSON**) dans `core/saves/*.json`

### 🔧 Fonctionnalités optionnelles / extensions

- Types de héros différenciés
- Enrichissement des monstres
- Amélioration des pièges
- Autres stratégies d’IA
- Plusieurs vagues consécutives

---

## 🖥️ Interfaces utilisateur

Le projet propose **plusieurs interfaces**, toutes connectées au même moteur métier.

### 🖥️ Interface Terminal (TUI)

- Affichage ASCII de la grille
- Commandes **textuelles** (CLI)
- Simulation pas à pas
- Affichage :
  - de l’état du donjon,
  - du budget,
  - du score de la vague

➡️ Interface **quasi finalisée**, utilisée comme référence fonctionnelle.

### 🌐 Interface Web

- Application Web locale (HTML / CSS / JavaScript)
- Serveur intégré
- Fonctionnalités déjà présentes :
  - page d’accueil,
  - textures,
  - zoom,
  - **vue 3D** du donjon,
  - affichage du budget

➡️ Interface orientée **visualisation et démonstration**.

---

## 🧱 Architecture

L’architecture est **modulaire**, inspirée du modèle **MVC**, et organisée en modules Maven.

### Organisation du projet

core/ → moteur métier (logique du jeu)
tui/ → interface terminal
web/ → interface web
docs/ → documentation


### Principes respectés

- Séparation stricte des responsabilités
- Faible couplage / forte cohésion
- Aucune logique métier dans les interfaces
- Code testable et extensible
- Ajout de nouvelles IA sans modifier le moteur

### Patrons de conception utilisés

- **Strategy** : stratégies d’IA (BFS `bfs` / Web : "Chasse du Labyrinthe", Dijkstra `dijkstra` / Web : "Marche des Ombres", Safest `safest` / Web : "Chemin du Templier")
- **Facade / Controller** : orchestration des actions
- **Factory / Creator** : création des entités
- **Observer** (ou équivalent) : propagation des changements vers les vues

---

## 🧠 Intelligence artificielle

Les héros utilisent des stratégies interchangeables :

- **Stratégie “plus court chemin”** (BFS — `bfs`, Web : "Chasse du Labyrinthe")  
  - minimise le nombre de cases parcourues

- **Stratégie “chemin le moins dangereux”** (Dijkstra — `dijkstra`, Web : "Marche des Ombres")  
  - minimise un **coût global** (ex : pièges)

- **Stratégie “safest”** (`safest`, Web : "Chemin du Templier")  
  - minimise une estimation de “danger” (pièges + menace des monstres)

Le choix de la stratégie peut être effectué **au lancement d’une vague**.

---

## 🧪 Tests

Des **tests unitaires** sont fournis pour le module `core`, couvrant notamment :

- le déplacement des héros,
- les combats,
- la gestion des vagues,
- le calcul du score,
- le comportement des IA (BFS `bfs` / Web : "Chasse du Labyrinthe", Dijkstra `dijkstra` / Web : "Marche des Ombres", Safest `safest` / Web : "Chemin du Templier"),
- l’intégration minimale TUI.

### Lancer les tests

Depuis la racine du projet :

```bash
mvn clean test
```
## 🤖 Usage des assistants d’IA

Le projet fait un usage **raisonné, critique et documenté** d’assistants d’IA  
(ChatGPT, Gemini, etc.).

📄 Voir le fichier :  
`docs/IA_USAGE.md`

Ce document détaille :
- le contexte de chaque interaction,
- les propositions de l’IA,
- les décisions prises (*conservé / adapté / rejeté*),
- le raisonnement de l’équipe.

---

## 🚀 Lancement du projet

### Prérequis

- **Java 17+** (OpenJDK / Temurin)
- **Maven 3.9+**
- Un navigateur web (pour l’interface Web)
### Compilation

```bash
mvn clean package
```
### Lancement de l'interface Terminal 

```bash
mvn -pl tui exec:java "-Dexec.mainClass=fr.communautedelanneau.dungeon.tui.Main"
```

### Lancement de l'interface Web

```bash
mvn -f web/pom.xml exec:java
```

Puis ouvrir `http://localhost:4567`.
## 📂 Documentation

Toute la documentation du projet est disponible dans :

docs/
├── adr/                     # Architecture Decision Records
├── uml/                     # diagrammes UML
├── ui-sketches.md            # croquis / notes UI
├── IA_USAGE.md              # journal d’usage de l’IA
├── ROADMAP.md               # vision globale
├── SPRINT_PLANNING_DAY_X.md
├── SPRINT_RETROSPECTIVE_DAY_X.md

## 👥 Équipe

### Projet réalisé par le Groupe 02 :

Lukas Fauré — lukas.faure@telecomnancy.eu

Shanthoosh Senthuran — shanthoosh.senthuran@telecomnancy.eu

Clément Siccardi — clement.siccardi@telecomnancy.eu

Yanis Stoutah — yanis.stoutah@telecomnancy.eu

### Dans le cadre de la CodingWeek 2026 — TELECOM Nancy.
