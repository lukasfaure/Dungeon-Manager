package fr.communautedelanneau.dungeon.web.controller;

import com.google.gson.Gson;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.web.dto.DungeonDtoMapper;
import static spark.Spark.get;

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
    }
}