package fr.communautedelanneau.dungeon.web.controller;





import com.google.gson.Gson;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.web.dto.DungeonDtoMapper;
import fr.communautedelanneau.dungeon.web.dto.EditResultDto;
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
        post("/api/tiles", (req, res) -> {
            res.type("application/json");
            res.status(501); // Not Implemented
            return gson.toJson(EditResultDto.ko("NOT_IMPLEMENTED", "Placement de tuile non encore implémenté côté core."));
        });

        delete("/api/tiles", (req, res) -> {
            res.type("application/json");
            res.status(501);
            return gson.toJson(EditResultDto.ko("NOT_IMPLEMENTED", "Suppression de tuile non encore implémentée côté core."));
        });

                
        get("/", (req, res) -> {
            res.redirect("/index.html"); 
            return null;
        });

        get("/game", (req, res) -> {

            res.redirect("/game.html");
            return null;
        });
        /* 
        post("/api/tiles", (req, res) -> {
            res.type("application/json");

            TileEditRequest body = gson.fromJson(req.body(), TileEditRequest.class);

            var facade = GameFacade.getInstance();
            var pos = new Position(body.x(), body.y());
            var tile = WebTileAdapter.toTile(body.tile());

            var result = facade.editor().place(pos, tile);

            if (result.success) {
                return gson.toJson(EditResultDto.ok(result.message));
            }
            res.status(400);
            return gson.toJson(EditResultDto.ko(result.code, result.message));
        });

        delete("/api/tiles", (req, res) -> {
            res.type("application/json");

            int x = Integer.parseInt(req.queryParams("x"));
            int y = Integer.parseInt(req.queryParams("y"));

            var facade = GameFacade.getInstance();
            var pos = new Position(x, y);

            var result = facade.editor().remove(pos);

            if (result.success) {
                return gson.toJson(EditResultDto.ok(result.message));
            }
            res.status(400);
            return gson.toJson(EditResultDto.ko(result.code, result.message));
        });
        */
    }
}