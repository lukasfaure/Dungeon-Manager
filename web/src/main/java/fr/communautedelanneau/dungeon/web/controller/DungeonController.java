package fr.communautedelanneau.dungeon.web.controller;

import java.util.ArrayList;
import java.util.List;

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
import fr.communautedelanneau.dungeon.web.dto.StatusDto;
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
                EditResult result = facade.editor().place(tileId, pos);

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

                EditResult result = facade.editor().placeMonster(pos, body.monsterType());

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

               
                EditResult result = facade.editor().remove(new Position(x, y));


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

            return gson.toJson(new StatusDto(
                facade.editor().budgetManager().remaining(),
                waveEditor.getCurrentLevel(),
                manager.getWaitingQueueSize(),
                manager.isWaveEmpty(),
                heroes,
                monsters
            ));
        });

        post("/api/wave/start", (req, res) -> {
            res.type("application/json");
            GameFacade.getInstance().waveEditor().startNewWave();
            return gson.toJson(EditResultDto.ok("Vague démarrée"));
        });

        post("/api/wave/next", (req, res) -> {
            res.type("application/json");
            var waveEditor = GameFacade.getInstance().waveEditor();
            waveEditor.playNextTurn();
            String event = waveEditor.consumeLastEvent();
            int waiting = waveEditor.getWaveManager().getWaitingQueueSize();
            String msg = event != null ? event : "Tour simulé. Héros en attente : " + waiting;
            return gson.toJson(EditResultDto.ok(msg));
        });

        post("/api/reset", (req, res) -> {
            res.type("application/json");
            GameFacade.getInstance().reset();
            return gson.toJson(EditResultDto.ok("Réinitialisation effectuée"));
        });
    }
}
