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
import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;
import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import fr.communautedelanneau.dungeon.web.adapter.WebTileAdapter;
import fr.communautedelanneau.dungeon.web.dto.ActorDto;
import fr.communautedelanneau.dungeon.web.dto.BudgetDto;
import fr.communautedelanneau.dungeon.web.dto.DungeonDtoMapper;
import fr.communautedelanneau.dungeon.web.dto.EditResultDto;
import fr.communautedelanneau.dungeon.web.dto.MonsterRequest;
import fr.communautedelanneau.dungeon.web.dto.SaveRequest;
import fr.communautedelanneau.dungeon.web.dto.StatusDto;
import fr.communautedelanneau.dungeon.web.dto.StrategyRequest;
import fr.communautedelanneau.dungeon.web.dto.TileEditRequest;
import fr.communautedelanneau.dungeon.web.dto.WaveStatusDto;
import static spark.Spark.delete;
import static spark.Spark.get;
import static spark.Spark.post;

public final class DungeonController {

    private static final Gson gson = new Gson();

    private DungeonController() {}

    public static void registerRoutes() {

        get("/api/health", (req, res) -> "ok");

        get("/api/dungeon", (req, res) -> {
            res.type("application/json");
            var dungeon = GameFacade.getInstance().dungeon();
            var dto = DungeonDtoMapper.toDto(dungeon);
            return gson.toJson(dto);
        });

        get("/api/budget", (req, res) -> {
            res.type("application/json");
            int remaining = GameFacade.getInstance().editor().budgetManager().remaining();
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

                var facade = GameFacade.getInstance();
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
            var facade = GameFacade.getInstance();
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

                var facade = GameFacade.getInstance();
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

                var facade = GameFacade.getInstance();

               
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
            var waveEditor = GameFacade.getInstance().waveEditor();
            var manager = waveEditor.getWaveManager();
            return gson.toJson(new WaveStatusDto(
                waveEditor.getCurrentLevel(),
                manager.getWaitingQueueSize(),
                manager.isWaveEmpty()
            ));
        });

        get("/api/status", (req, res) -> {
            res.type("application/json");
            var facade = GameFacade.getInstance();
            var dungeon = facade.dungeon();
            Grid grid = dungeon.grid();
            List<ActorDto> heroes = new ArrayList<>();
            List<ActorDto> monsters = new ArrayList<>();

            for (int y = 0; y < grid.height(); y++) {
                for (int x = 0; x < grid.width(); x++) {
                    Cell cell = grid.cellAt(new Position(x, y));
                    var occ = cell.getOccupant();
                    if (occ instanceof Hero hero) {
                        heroes.add(new ActorDto(hero.type(), hero.getHp(), x, y));
                    }
                    Monster monster = cell.getMonsters();
                    if (monster != null) {
                        monsters.add(new ActorDto(monster.type(), monster.getHp(), x, y));
                    }
                }
            }

            var waveEditor = facade.waveEditor();
            var manager = waveEditor.getWaveManager();
            var history = waveEditor.getScoreHistory();
            var lastSummary = history.getLastSummary();
            int lastScore = lastSummary != null ? lastSummary.score() : 0;
            int totalScore = history.getTotalScore();
            if (lastScore < 0) lastScore = 0;
            if (totalScore < 0) totalScore = 0;
            boolean treasureReached = manager.treasureReached();
            if (manager.isWaveEmpty() && lastSummary != null) {
                treasureReached = lastSummary.result().treasureReached();
            }

            return gson.toJson(new StatusDto(
                facade.editor().budgetManager().remaining(),
                waveEditor.getCurrentLevel(),
                manager.getWaitingQueueSize(),
                manager.isWaveEmpty(),
                facade.canEdit(),
                treasureReached,
                heroes,
                monsters,
                lastScore,
                totalScore
            ));
        });

        get("/api/strategy", (req, res) -> {
            res.type("application/json");
            String name = GameFacade.getInstance().waveEditor().getStrategyName();
            return gson.toJson(new StrategyRequest(name));
        });

        post("/api/strategy", (req, res) -> {
            res.type("application/json");
            StrategyRequest body = gson.fromJson(req.body(), StrategyRequest.class);
            if (body == null || body.name() == null || body.name().trim().isEmpty()) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("BAD_REQUEST", "Stratégie manquante"));
            }
            EditResult result = GameFacade.getInstance().setHeroStrategy(body.name());
            if (!result.success) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("STRATEGY_FAILED", result.message));
            }
            return gson.toJson(EditResultDto.ok(result.message));
        });

        post("/api/wave/start", (req, res) -> {
            res.type("application/json");
            EditResult result = GameFacade.getInstance().startWave();
            if (!result.success) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("WAVE_START_FAILED", result.message));
            }
            return gson.toJson(EditResultDto.ok(result.message));
        });

        post("/api/wave/abort", (req, res) -> {
            res.type("application/json");
            EditResult result = GameFacade.getInstance().abortWave();
            if (!result.success) {
                res.status(400);
                return gson.toJson(EditResultDto.ko("WAVE_ABORT_FAILED", result.message));
            }
            return gson.toJson(EditResultDto.ok(result.message));
        });

        post("/api/wave/next", (req, res) -> {
            res.type("application/json");
            try {
                var facade = GameFacade.getInstance();
                if (facade.canEdit()) {
                    res.status(400);
                    return gson.toJson(EditResultDto.ko("NO_WAVE", "Aucune vague en cours."));
                }
                var waveEditor = facade.waveEditor();
                facade.nextTurn();
                String event = waveEditor.consumeLastEvent();
                int waiting = waveEditor.getWaveManager().getWaitingQueueSize();
                String msg = event != null ? event : "Tour simulé. Héros en attente : " + waiting;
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
            GameFacade.getInstance().saveGame(name);
            if (!Files.exists(target)) {
                res.status(500);
                return gson.toJson(EditResultDto.ko("SAVE_FAILED", "Sauvegarde impossible"));
            }
            return gson.toJson(EditResultDto.ok("Sauvegarde créée"));
        });

        post("/api/load", (req, res) -> {
            res.type("application/json");
            if (!GameFacade.getInstance().canEdit()) {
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
            GameFacade.getInstance().loadGame(name);
            return gson.toJson(EditResultDto.ok("Sauvegarde chargée"));
        });

        post("/api/reset", (req, res) -> {
            res.type("application/json");
            GameFacade.getInstance().reset();
            return gson.toJson(EditResultDto.ok("Réinitialisation effectuée"));
        });
    }
}
