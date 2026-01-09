# 🖥️ Interface Terminal (TUI) — Dungeon Manager

La TUI est une interface en ligne de commande : saisie de commandes texte, puis rendu ASCII de la grille.

## Légende de la grille (ASCII)

| Symbole | Signification |
| :---: | :--- |
| `.` | Sol |
| `#` | Mur |
| `^` | Piège |
| `E` | Entrée |
| `T` | Trésor |
| `H` | Héros |
| `G` | Goblin |
| `N` | Nazgûl |
| `U` | Urukhai |

## Commandes

### Général
- `help` : liste les commandes
- `show` : affiche le donjon
- `quit` / `exit` : quitte l’application

### Édition (hors vague)
- `place <floor|wall|trap|entry|treasure> <x> <y>`
- `remove <x> <y>`
- `addmonster <goblin|nazgul|urukhai> <x> <y>`
- `resize` (agrandit) / `resize down` (réduit)
- `strategy` (affiche) / `strategy <bfs|dijkstra|safest>` (choisit) — Web : `bfs` = "Chasse du Labyrinthe", `dijkstra` = "Marche des Ombres", `safest` = "Chemin du Templier"
- `save <name>` / `load <name>` / `game_remove <name>`

### Simulation (pendant une vague)
- `start` : lance la vague (si la stratégie est définie et le trésor accessible)
- `n` : joue le tour suivant
- `score` : affiche le tableau des scores (vagues terminées)
