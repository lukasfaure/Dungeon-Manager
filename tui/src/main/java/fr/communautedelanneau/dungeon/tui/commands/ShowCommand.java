package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.tui.render.DungeonRenderer;

public class ShowCommand implements Command {

    private final GameFacade facade;

    public ShowCommand(GameFacade facade) {
        this.facade = facade;
    }

    @Override
    public void execute() {
        int budget = facade.editor().budgetManager().remaining();
        DungeonRenderer.render(facade.dungeon(), budget);
    }
}
