package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.edit.EditResult;

public class StartCommand implements Command {

    @Override
    public void execute() {
        EditResult result = GameFacade.getInstance().startWave();
        System.out.println(result.message);
    }

    @Override
    public boolean isMutating() {
        return true; // la phase change + la grille va évoluer
    }
}
