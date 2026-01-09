package fr.communautedelanneau.dungeon.web;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.web.controller.DungeonController;
import static spark.Spark.awaitInitialization;
import static spark.Spark.port;
import static spark.Spark.staticFiles;


public final class WebServer {

    private static WebGameObserver webObserver;

    private WebServer() {
        // utility class
    }

    public static void main(String[] args) {
        port(4567);
        staticFiles.location("/public");

        GameFacade facade = new GameFacade();
        webObserver = new WebGameObserver();
        facade.addObserver(webObserver);
        
        DungeonController.registerRoutes(facade, webObserver);
        
        awaitInitialization();
        System.out.println("Web server started on http://localhost:4567");
    }

    public static WebGameObserver getWebObserver() {
        return webObserver;
    }
}
