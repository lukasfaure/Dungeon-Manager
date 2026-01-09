# 🌐 Module Web — Dungeon Manager

Serveur Web local (SparkJava) + frontend statique dans `web/src/main/resources/public/`.

## 🚀 Lancer le serveur

Depuis la racine du projet :
```bash
mvn -f web/pom.xml exec:java
```

Puis ouvrir :
- `http://localhost:4567/` (home)
- `http://localhost:4567/game` (jeu)

## 🔌 API (principaux endpoints)
- `GET /api/health`
- `GET /api/dungeon`
- `GET /api/budget`
- `POST /api/tiles`
- `DELETE /api/tiles`
- `POST /api/monsters`
- `POST /api/dungeon/expand`
- `GET /api/strategy` / `POST /api/strategy`
- `POST /api/wave/start` / `POST /api/wave/next` / `POST /api/wave/abort`
- `GET /api/saves`
- `POST /api/save`
- `POST /api/load`
- `POST /api/reset`
- `GET /api/wave`
- `GET /api/events/poll`

## 🧠 Stratégies (valeur API / label UI Web)
- `bfs` — "Chasse du Labyrinthe"
- `dijkstra` — "Marche des Ombres"
- `safest` — "Chemin du Templier"
