package fr.communautedelanneau.dungeon.tui;

import fr.communautedelanneau.dungeon.core.app.GameFacade;

public final class Main {

    private Main() {
        // utility class
    }

    public static void main(String[] args) {
        GameFacade facade = new GameFacade();
        facade.addObserver(new TuiGameObserver());
        new TuiController(facade).run();
    }
}
