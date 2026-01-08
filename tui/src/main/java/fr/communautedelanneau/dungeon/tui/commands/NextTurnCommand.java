package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;

public class NextTurnCommand implements Command {

    @Override
    public void execute() {
        GameFacade.getInstance().nextTurn(); // ✅ passe par le Facade
    }

    @Override
    public boolean isMutating() {
        return true; // la simulation modifie la grille
    }
}
