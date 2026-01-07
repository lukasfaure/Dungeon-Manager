package fr.communautedelanneau.dungeon.web;
import fr.communautedelanneau.dungeon.web.controller.DungeonController;
import static spark.Spark.awaitInitialization;
import static spark.Spark.port;
import static spark.Spark.staticFiles;


public final class WebServer {

    private WebServer() {
        // utility class
    }

    public static void main(String[] args) {
        port(4567);
        staticFiles.location("/public");

        DungeonController.registerRoutes();
        
        awaitInitialization();
        System.out.println("Web server started on http://localhost:4567");
    }
}