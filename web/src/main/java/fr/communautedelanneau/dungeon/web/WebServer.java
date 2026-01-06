package fr.communautedelanneau.dungeon.web;

import static spark.Spark.awaitInitialization;
import static spark.Spark.get;
import static spark.Spark.port;

public final class WebServer {

    private WebServer() {
        // utility class
    }

    public static void main(String[] args) {
        port(4567);

        // juste pour vérifier que le serveur démarre
        get("/health", (req, res) -> "ok");

        awaitInitialization();
        System.out.println("Web server started on http://localhost:4567");
    }
}