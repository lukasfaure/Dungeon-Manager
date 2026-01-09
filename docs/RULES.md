# Règles du Jeu - Dungeon Manager

![Seigneur du Donjon](dungeon_lord.png)

## 1. Concept

“Vous n’êtes pas le héros… Vous êtes le seigneur du donjon qui construit les pièges et organise la défense.”.
Votre rôle est de concevoir un parcours défensif sur une grille 2D pour empêcher des vagues d'aventuriers d'atteindre votre trésor.

## 2. Le Donjon

**La Grille** : Le jeu se déroule sur une grille 2D (par défaut 8x8) redimensionnable (par pas de 2, min 4x4).
**Points d'intérêt** : Le donjon comporte obligatoirement une case "Entrée" (départ des héros) et une case "Trésor" (objectif des héros).
**Budget de construction** : Vous disposez d'un budget initial. Chaque élément placé déduit un coût de ce total.
    **Éléments de construction** :
        **Murs** : Objets bloquants empêchant le passage.
        **Pièges** : Infligent des dégâts aux héros lorsqu'ils passent sur la case.
        **Monstres (Optionnel)** : Peuvent posséder des caractéristiques de dégâts et de portée.

## 3. Les Héros (PNJ)

**Caractéristiques** : Chaque héros possède des points de vie (PV) et une position (ligne, colonne).
**Cycle de vie** : Un héros meurt si ses PV tombent à 0 ou moins.
**Déplacement** : À chaque tour, le héros choisit une case voisine vers laquelle se déplacer selon sa stratégie d'IA.

## 4. Intelligences Artificielles (IA)

Avant chaque vague, le joueur choisit la stratégie de déplacement des héros :
**Plus court chemin (`bfs`, Web : "Chasse du Labyrinthe")** : Cherche un chemin de distance minimale (BFS).
**Le moins dangereux (`dijkstra`, Web : "Marche des Ombres")** : Cherche un chemin en minimisant un coût global (ex : pièges).
**Safest (`safest`, Web : "Chemin du Templier")** : Cherche un chemin en minimisant une estimation de danger (pièges + menace des monstres).

## 5. Déroulement d'une Vague et Score

**Conditions d'arrêt** : La simulation s'arrête quand tous les héros sont morts (Victoire) ou dès qu'un héros atteint le trésor (Défaite).
**Calcul du score** : Un score final est attribué en fonction du nombre de héros vaincus, du coût de construction et du succès de la défense.
**Feedback** : Un récapitulatif affiche le nombre de héros engagés/vaincus, le statut du trésor et le score total.

## 6. Sauvegarde et Chargement

Le jeu permet de sauvegarder et de recharger la configuration de votre donjon.
