package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.tui.render.DungeonRenderer;

public class ShowCommand implements Command {

    @Override
    public void execute() {
        GameFacade facade = GameFacade.getInstance();
        //int budget = facade.editor().remainingBudget();
        //DungeonRenderer.render(facade.dungeon(), budget);
        DungeonRenderer.render(facade.dungeon(),100);
    }
}