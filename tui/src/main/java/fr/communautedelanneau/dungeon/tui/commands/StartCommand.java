package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.edit.EditResult;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class StartCommand implements Command {

    private final GameFacade facade;

    public StartCommand(GameFacade facade) {
        this.facade = facade;
    }

    @Override
    public void execute() {
        EditResult result = facade.startWave();
        String color = result.success ? Ansi.GOLD : Ansi.RED;
        System.out.println(color + result.message + Ansi.RESET);
    }

    @Override
    public boolean isMutating() {
        return true; // la phase change + la grille va évoluer
    }
}
