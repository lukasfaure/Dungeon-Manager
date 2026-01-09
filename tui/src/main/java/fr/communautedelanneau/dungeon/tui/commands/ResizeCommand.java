package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.edit.EditResult;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class ResizeCommand implements Command {
    private final GameFacade facade;
    private final String action; // "up" ou "down" (up pour monter de +2x2 et down pour -2x2

    public ResizeCommand(GameFacade facade, String action) {
        this.facade = facade;
        this.action = action;
    }

    public static ResizeCommand from(GameFacade facade, String[] parts) {
        if (parts.length < 2) return new ResizeCommand(facade, "up");
        return new ResizeCommand(facade, parts[1]);
    }

    @Override
    public void execute() {
        EditResult result;

        if ("down".equalsIgnoreCase(action)) {
            result = facade.downgradeSize(); 
        } else {
            result = facade.upgradeSize(); 
        }
        String color = result.success ? Ansi.GREEN : Ansi.RED;
        System.out.println(color + result.message + Ansi.RESET);
    }

    @Override
    public boolean isMutating() {
        return true;
    }
}
