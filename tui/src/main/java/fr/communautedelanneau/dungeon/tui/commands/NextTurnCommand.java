package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;

public class NextTurnCommand implements Command {

    private final GameFacade facade;

    public NextTurnCommand(GameFacade facade) {
        this.facade = facade;
    }

    @Override
    public void execute() {
        facade.nextTurn(); // ✅ passe par le Facade
    }

    @Override
    public boolean isMutating() {
        return true; // la simulation modifie la grille
    }
}
