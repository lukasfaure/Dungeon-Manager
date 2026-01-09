package fr.communautedelanneau.dungeon.web.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.google.gson.Gson;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.edit.EditResult;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.web.adapter.WebTileAdapter;
import fr.communautedelanneau.dungeon.web.dto.BudgetDto;
import fr.communautedelanneau.dungeon.web.dto.DungeonDtoMapper;
import fr.communautedelanneau.dungeon.web.dto.EditResultDto;
import fr.communautedelanneau.dungeon.web.dto.MonsterRequest;
import fr.communautedelanneau.dungeon.web.dto.SaveRequest;
import fr.communautedelanneau.dungeon.web.dto.StrategyRequest;
import fr.communautedelanneau.dungeon.web.dto.TileEditRequest;
import fr.communautedelanneau.dungeon.web.dto.WaveStatusDto;
import fr.communautedelanneau.dungeon.web.WebGameObserver;
import fr.communautedelanneau.dungeon.web.service.GameStatusService;
import static spark.Spark.delete;
import static spark.Spark.get;
import static spark.Spark.post;

public final class DungeonController {

    private static final Gson gson = new Gson();
    private static final GameStatusService statusService = new GameStatusService();

    private DungeonController() {}

public static void registerRoutes(GameFacade facade, WebGameObserver observer) {

        get("/api/health", (req, res) -> "ok");

        get("/api/dungeon", (req, res) -> {
            res.type("application/json");
            var dungeon = facade.dungeon();
            var dto = DungeonDtoMapper.toDto(dungeon);
            return gson.toJson(dto);
        });

        get("/api/budget", (req, res) -> {
            res.type("application/json");
            int remaining = facade.editor().budgetManager().remaining();
            return gson.toJson(new BudgetDto(remaining));
        });

        get("/", (req, res) -> {
            res.redirect("/index.html");
            return null;
        });

        get("/game", (req, res) -> {
            res.redirect("/game.html");
            return null;
        });

        post("/api/tiles", (req, res) -> {
            res.type("application/json");

            try {
                TileEditRequest body = gson.fromJson(req.body(), TileEditRequest.class);
                if (body == null) {
                    res.status(400);
                    return gson.toJson(EditResultDto.ko("BAD_REQUEST", "Body JSON invalide"));
                }

                var pos = new Position(body.x(), body.y());

                // UI: "WallTile" -> Core: "wall"
                var tileId = WebTileAdapter.toCoreTileId(body.tile());

                // Core attendu : place(String tileId, Position pos)
                EditResult result = facade.place(tileId, pos);

                if (result.success) {
                    return gson.toJson(EditResultDto.ok(result.message));
                }
                res.status(400);
                return gson.toJson(EditResultDto.ko("EDIT_FAILED", result.message));

            } catch (IllegalArgumentException e) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("BAD_REQUEST", e.getMessage()));
            } catch (Exception e) {
                res.status(500);
                return gson.toJson(EditResultDto.ko("INTERNAL_ERROR", "Erreur serveur"));
            }
        });

        post("/api/dungeon/expand", (req, res) -> {
            res.type("application/json");
            EditResult result = facade.upgradeSize();
            if (result.success) {
                return gson.toJson(EditResultDto.ok(result.message));
            }
            res.status(400);
            return gson.toJson(EditResultDto.ko("EDIT_FAILED", result.message));
        });

        post("/api/monsters", (req, res) -> {
            res.type("application/json");

            try {
                MonsterRequest body = gson.fromJson(req.body(), MonsterRequest.class);
                if (body == null) {
                    res.status(400);
                    return gson.toJson(EditResultDto.ko("BAD_REQUEST", "Body JSON invalide"));
                }

                var pos = new Position(body.x(), body.y());

                EditResult result = facade.addMonster(pos, body.monsterType());

                if (result.success) {
                    return gson.toJson(EditResultDto.ok(result.message));
                }
                res.status(400);
                return gson.toJson(EditResultDto.ko("EDIT_FAILED", result.message));

            } catch (IllegalArgumentException e) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("BAD_REQUEST", e.getMessage()));
            } catch (Exception e) {
                res.status(500);
                return gson.toJson(EditResultDto.ko("INTERNAL_ERROR", "Erreur serveur"));
            }
        });

        delete("/api/tiles", (req, res) -> {
            res.type("application/json");

            try {
                String xs = req.queryParams("x");
                String ys = req.queryParams("y");

                if (xs == null || ys == null) {
                    res.status(400);
                    return gson.toJson(EditResultDto.ko("BAD_REQUEST", "Paramètres manquants: x et y"));
                }

                int x = Integer.parseInt(xs);
                int y = Integer.parseInt(ys);


               
                EditResult result = facade.remove(new Position(x, y));


                if (result.success) {
                    return gson.toJson(EditResultDto.ok(result.message));
                }
                res.status(400);
                return gson.toJson(EditResultDto.ko("EDIT_FAILED", result.message));

            } catch (NumberFormatException e) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("BAD_REQUEST", "x et y doivent être des entiers"));
            } catch (IllegalArgumentException e) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("BAD_REQUEST", e.getMessage()));
            } catch (Exception e) {
                res.status(500);
                return gson.toJson(EditResultDto.ko("INTERNAL_ERROR", "Erreur serveur"));
            }
        });

        get("/api/wave", (req, res) -> {
            res.type("application/json");
            var waveEditor = facade.waveEditor();
            var manager = waveEditor.getWaveManager();
            return gson.toJson(new WaveStatusDto(
                waveEditor.getCurrentLevel(),
                manager.getWaitingQueueSize(),
                manager.isWaveEmpty()
            ));
        });

        get("/api/status", (req, res) -> {
            res.type("application/json");
            return gson.toJson(statusService.buildStatus(facade));
        });

        get("/api/strategy", (req, res) -> {
            res.type("application/json");
            String name = facade.waveEditor().getStrategyName();
            return gson.toJson(new StrategyRequest(name));
        });

        post("/api/strategy", (req, res) -> {
            res.type("application/json");
            StrategyRequest body = gson.fromJson(req.body(), StrategyRequest.class);
            if (body == null || body.name() == null || body.name().trim().isEmpty()) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("BAD_REQUEST", "Stratégie manquante"));
            }
            EditResult result = facade.setHeroStrategy(body.name());
            if (!result.success) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("STRATEGY_FAILED", result.message));
            }
            return gson.toJson(EditResultDto.ok(result.message));
        });

        post("/api/wave/start", (req, res) -> {
            res.type("application/json");
            EditResult result = facade.startWave();
            if (!result.success) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("WAVE_START_FAILED", result.message));
            }
            return gson.toJson(EditResultDto.ok(result.message));
        });

        post("/api/wave/abort", (req, res) -> {
            res.type("application/json");
            EditResult result = facade.abortWave();
            if (!result.success) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("WAVE_ABORT_FAILED", result.message));
            }
            return gson.toJson(EditResultDto.ok(result.message));
        });

        post("/api/wave/next", (req, res) -> {
            res.type("application/json");
            try {
                if (facade.canEdit()) {
                    res.status(400);
                    return gson.toJson(EditResultDto.ko("NO_WAVE", "Aucune vague en cours."));
                }
                var waveEditor = facade.waveEditor();
                facade.nextTurn();
                var event = waveEditor.consumeLastEvent();
                int waiting = waveEditor.getWaveManager().getWaitingQueueSize();
                String msg;
                if (event instanceof fr.communautedelanneau.dungeon.core.model.events.TreasureReachedEvent) {
                    msg = "Défaite : le trésor a été atteint.";
                } else if (event instanceof fr.communautedelanneau.dungeon.core.model.events.HeroDiedEvent) {
                    msg = "Un héros est mort.";
                } else {
                    msg = "Tour simulé. Héros en attente : " + waiting;
                }
                return gson.toJson(EditResultDto.ok(msg));
            } catch (Exception e) {
                res.status(500);
                return gson.toJson(EditResultDto.ko("INTERNAL_ERROR", "Erreur serveur"));
            }
        });

        get("/api/saves", (req, res) -> {
            res.type("application/json");
            Path dir = Path.of("core", "saves");
            if (!Files.exists(dir)) {
                return gson.toJson(new ArrayList<>());
            }
            try (var stream = Files.list(dir)) {
                List<String> saves = stream
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .map(path -> path.getFileName().toString().replaceFirst("\\.json$", ""))
                    .sorted(Comparator.naturalOrder())
                    .collect(Collectors.toList());
                return gson.toJson(saves);
            } catch (Exception e) {
                res.status(500);
                return gson.toJson(EditResultDto.ko("INTERNAL_ERROR", "Erreur serveur"));
            }
        });

        post("/api/save", (req, res) -> {
            res.type("application/json");
            SaveRequest body = gson.fromJson(req.body(), SaveRequest.class);
            if (body == null || body.name() == null || body.name().trim().isEmpty()) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("BAD_REQUEST", "Nom de sauvegarde manquant"));
            }
            String name = body.name().trim();
            if (name.endsWith(".json")) {
                name = name.substring(0, name.length() - 5);
            }
            if (name.contains("/") || name.contains("\\")) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("BAD_REQUEST", "Nom de sauvegarde invalide"));
            }
            Path target = Path.of("core", "saves", name + ".json");
            if (Files.exists(target)) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("SAVE_EXISTS", "Une sauvegarde existe déjà"));
            }
            var result = facade.saveGame(name);
            if (!result.success) {
                res.status(500);
                return gson.toJson(EditResultDto.ko("SAVE_FAILED", result.message));
            }
            return gson.toJson(EditResultDto.ok(result.message));
        });

        post("/api/load", (req, res) -> {
            res.type("application/json");
            if (!facade.canEdit()) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("WAVE_RUNNING", "Impossible de charger pendant une vague."));
            }
            SaveRequest body = gson.fromJson(req.body(), SaveRequest.class);
            if (body == null || body.name() == null || body.name().trim().isEmpty()) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("BAD_REQUEST", "Nom de sauvegarde manquant"));
            }
            String name = body.name().trim();
            if (name.endsWith(".json")) {
                name = name.substring(0, name.length() - 5);
            }
            if (name.contains("/") || name.contains("\\")) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("BAD_REQUEST", "Nom de sauvegarde invalide"));
            }
            Path target = Path.of("core", "saves", name + ".json");
            if (!Files.exists(target)) {
                res.status(404);
                return gson.toJson(EditResultDto.ko("SAVE_NOT_FOUND", "Sauvegarde introuvable"));
            }
            var result = facade.loadGame(name);
            if (!result.success) {
                res.status(500);
                return gson.toJson(EditResultDto.ko("LOAD_FAILED", result.message));
            }
            return gson.toJson(EditResultDto.ok(result.message));
        });

        post("/api/reset", (req, res) -> {
            res.type("application/json");
            facade.reset();
            return gson.toJson(EditResultDto.ok("Réinitialisation effectuée"));
        });

        // Endpoint pour récupérer les événements (polling léger côté client)
        // Alternative à SSE pour compatibilité avec SparkJava
        get("/api/events/poll", (req, res) -> {
            res.type("application/json");
            var event = observer.pollEvent();
            if (event == null) {
                return gson.toJson(new java.util.HashMap<String, Object>() {{
                    put("type", "none");
                }});
            }
            return gson.toJson(formatEventJson(event));
        });
    }

    private static java.util.Map<String, Object> formatEventJson(fr.communautedelanneau.dungeon.core.model.events.GameEvent event) {
        if (event instanceof WebGameObserver.WaveStartedEvent) {
            return new java.util.HashMap<String, Object>() {{
                put("type", "wave_started");
            }};
        } else if (event instanceof WebGameObserver.WaveEndedEvent) {
            WebGameObserver.WaveEndedEvent e = (WebGameObserver.WaveEndedEvent) event;
            var summary = e.getSummary();
            return new java.util.HashMap<String, Object>() {{
                put("type", "wave_ended");
                put("heroesEngaged", summary.result().heroesEngaged());
                put("heroesKilled", summary.result().heroesKilled());
                put("treasureReached", summary.result().treasureReached());
                put("score", summary.score());
            }};
        } else if (event instanceof WebGameObserver.TurnPlayedEvent) {
            return new java.util.HashMap<String, Object>() {{
                put("type", "turn_played");
            }};
        } else if (event instanceof WebGameObserver.GameStateChangedEvent) {
            return new java.util.HashMap<String, Object>() {{
                put("type", "game_state_changed");
            }};
        }
        return new java.util.HashMap<String, Object>() {{
            put("type", "unknown");
        }};
    }
}
