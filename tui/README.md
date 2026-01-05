# Interface Terminal - Dungeon Manager

Ce document détaille les spécifications de l'interface utilisateur en mode terminal (TUI).

## Légende de la Grille (ASCII)

La grille représente le donjon sur une surface 2D. Les symboles suivants sont utilisés pour identifier les entités et le terrain :

| Symbole | Signification | Description |
| :---: | :--- | :--- |
| **E** | **Entrée** | Point de départ des héros au début de la vague |
| **T** | **Trésor** | L'objectif final que les héros cherchent à atteindre |
| **.** | **Sol** | Case libre permettant le déplacement standard |
| **#** | **Mur** | Case bloquante pour les héros et les monstres |
| **^** | **Piège** | Inflige des dégâts aux héros marchant sur la case |
| **M** | **Monstre** | Défenseur statique ou mobile possédant dégâts et portée |
| **H** | **Héros** | PNJ se déplaçant tour par tour pour atteindre le trésor |

## Commandes et Actions

### Phase d'Édition (Mode Éditeur)
**[P] Placer** : Permet de poser un élément (mur, piège, monstre) sur une case vide.
**[R] Retirer** : Supprime un élément de la grille pour récupérer des fonds dans le budget.
**[S] Sauvegarder** : Enregistre l'état actuel du donjon.
**[C] Charger** : Restaure une grille de donjon à partir d'un fichier de sauvegarde.
**[L] Lancer la vague** : Bascule vers le mode simulation après avoir choisi l'IA.
**[Q] Quitter** : Ferme l'application proprement.

### Phase de Simulation (Mode Vague)
**[Entrée]** : Avance la simulation au tour suivant.
**[Q]** : Arrête la simulation en cours pour revenir à l'éditeur.

## Informations de Statut
L'écran affiche en permanence les données suivantes :
**Budget restant** : Visualisation du coût total disponible pour la construction.
**Stratégie IA** : Indique l'algorithme choisi pour l'IA(Plus court chemin ou Moins dangereux).
**Journal de combat** : Affiche les PV restants des héros et leur position actuelle.