package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.edit.EditResult;

public class ResizeCommand implements Command {
    private final String action; // "up" ou "down" (up pour monter de +2x2 et down pour -2x2

    public ResizeCommand(String action) {
        this.action = action;
    }

    public static ResizeCommand from(String[] parts) {
        if (parts.length < 2) return new ResizeCommand("up");
        return new ResizeCommand(parts[1]);
    }

    @Override
    public void execute() {
        var editor = GameFacade.getInstance().editor();
        EditResult result;

        if ("down".equalsIgnoreCase(action)) {
            result = editor.downgradeSize();
        } else {
            result = editor.upgradeSize();
        }

        System.out.println(result.message);
    }

    @Override
    public boolean isMutating() {
        return true;
    }
}