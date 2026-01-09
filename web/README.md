# 🌐 Module Web — Dungeon Manager

Serveur Web local (SparkJava) + frontend statique dans `web/src/main/resources/public/`.

## 🚀 Lancer le serveur

Depuis la racine du projet :
```bash
mvn -pl web -am exec:java
```

Puis ouvrir :
- `http://localhost:4567/` (home)
- `http://localhost:4567/game` (jeu)

## 🔌 API (principaux endpoints)
- `GET /api/health`
- `GET /api/dungeon`
- `GET /api/budget`
- `POST /api/tiles`
- `POST /api/monsters`
- `POST /api/dungeon/expand`
- `GET /api/strategy` / `POST /api/strategy`
- `POST /api/wave/start` / `POST /api/wave/next` / `POST /api/wave/abort`
- `GET /api/saves`

## 🧠 Stratégies (valeur API / label UI Web)
- `bfs` — "Chasse du Labyrinthe"
- `dijkstra` — "Marche des Ombres"
- `safest` — "Chemin du Templier"
