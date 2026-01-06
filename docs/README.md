# 🏰 Dungeon Manager — CodingWeek 2026

> *Vous n’êtes pas le héros.  
> Vous êtes le seigneur du donjon.*

---

## 📌 Présentation

**Dungeon Manager** est un jeu de gestion et de simulation développé dans le cadre de la **CodingWeek 2026 (TELECOM Nancy)**.

Le joueur conçoit et défend un donjon représenté par une grille 2D en y plaçant des éléments (murs, pièges, etc.), puis lance des vagues de héros (PNJ) cherchant à atteindre le trésor.  
L’objectif est de protéger le trésor tout en maximisant un score.

Le projet met l’accent sur :
- une **architecture modulaire et testable**,
- la **programmation orientée objet**,
- l’usage de **patrons de conception**,
- une **utilisation raisonnée des assistants d’IA**.

---

## 🎮 Fonctionnalités

### ✅ Fonctionnalités principales (MVP)

- Édition d’un donjon sous forme de **grille 2D**
- Placement et suppression d’éléments :
  - murs (bloquants)
  - pièges (infligent des dégâts)
- Gestion d’un **budget de construction**
- Simulation de vagues de héros
- Déplacement des héros tour par tour
- Deux stratégies d’IA distinctes :
  - plus court chemin
  - chemin le moins dangereux
- Calcul et affichage d’un **score de fin de vague**
- Sauvegarde et chargement du donjon (format texte)

### 🔧 Fonctionnalités optionnelles

- Types de héros différents
- Monstres
- Événements ou messages d’ambiance
- Amélioration des pièges
- Autres stratégies d’IA

---

## 🖥️ Interfaces utilisateur

Le projet propose **deux interfaces distinctes**, partageant le même moteur métier :

- **Interface Terminal (TUI)**  
  - Affichage ASCII de la grille  
  - Menus clavier  
  - Simulation pas à pas  

- **Interface Web**  
  - HTML / CSS / JavaScript  
  - Serveur local  
  - Visualisation graphique du donjon  


---

## 🧱 Architecture

L’architecture est **inspirée du modèle MVC** et organisée en modules.

### Organisation du projet

core/ → moteur métier (logique du jeu)
tui/ → interface terminal
web/ → interface web
docs/ → documentation


### Principes respectés

- Séparation des responsabilités
- Faible couplage / forte cohésion
- Code testable
- Extensibilité (ajout de nouvelles stratégies d’IA sans modifier le moteur)

### Patrons de conception utilisés

- **Strategy** : IA de déplacement des héros
- **Controller** : orchestration des actions
- **Factory / Builder** : création des entités
- **Observer** (ou équivalent) : mise à jour des vues

---

## 🧠 Intelligence artificielle

Les héros utilisent des stratégies interchangeables :

- **Stratégie “plus court chemin”**  
  - Recherche du chemin minimal vers le trésor (BFS)

- **Stratégie “chemin le moins dangereux”**  
  - Prise en compte du coût des pièges (Dijkstra simplifié)

Le choix de la stratégie est effectué **au lancement de chaque vague**.

---

## 🧪 Tests

Des **tests unitaires** sont fournis pour le moteur métier (`core`) afin de valider notamment :

- l’application des dégâts,
- la mort ou la survie des héros,
- le calcul du score,
- le comportement minimal des stratégies d’IA.

### Lancer tous les tests
Depuis la racine du projet :

```bash
mvn test
```
---

## 🤖 Usage des assistants d’IA

Le projet fait un usage **raisonné et documenté** d’assistants d’IA (ChatGPT, Gemini, etc.).

📄 Voir le fichier : docs/IA_USAGE.md   


Ce document présente :
- le contexte des appels à l’IA,
- les réponses obtenues,
- les décisions prises (conservé / adapté / rejeté),
- le regard critique de l’équipe.

---

## 🚀 Lancement du projet ( à modifffffffff)

### Prérequis

- **Java 21** (OpenJDK / Temurin)
- **Maven 3.9+**
- Un navigateur web (pour l’interface Web)

### Lancement du moteur + interface terminal



mvn clean package
java -jar tui.jar


java -jar web.jar

### 📂 Documentation

Toute la documentation du projet est disponible dans le répertoire :

docs/
├── adr/                     # Architecture Decision Records
├── UML/                     # diagrammes UML
├── IA_USAGE.md              # journal d’usage de l’IA
├── ROADMAP.md               # backlog et vision globale
├── SPRINT_PLANNING_DAY_X.md
├── SPRINT_RETROSPECTIVE_DAY_X.md


### 👥 Équipe

Projet réalisé par :

Fauré Lukas - lukas.faure@telecomnancy.eu

Senthuran Shanthoosh - shanthoosh.senthuran@telecomnancy.eu

Siccardi Clément - clement.siccardi@telecomnancy.eu

Stoutah Yanis - yanis.stoutah@telecomnancy.eu

Dans le cadre de la CodingWeek 2026 — TELECOM Nancy.


