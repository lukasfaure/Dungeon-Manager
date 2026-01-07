package fr.communautedelanneau.dungeon.web.controller;

import com.google.gson.Gson;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.edit.EditResult;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.web.adapter.WebTileAdapter;
import fr.communautedelanneau.dungeon.web.dto.DungeonDtoMapper;
import fr.communautedelanneau.dungeon.web.dto.EditResultDto;
import fr.communautedelanneau.dungeon.web.dto.TileEditRequest;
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
    }
}