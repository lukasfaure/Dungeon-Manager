package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.edit.EditResult;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class RemoveCommand implements Command {

    private final GameFacade facade;
    private final Position pos;

    private RemoveCommand(GameFacade facade, Position pos) {
        this.facade = facade;
        this.pos = pos;
    }

    public static Command from(GameFacade facade, String[] parts) {
        if (parts.length != 3) {
            return () -> System.out.println(Ansi.BLUE + "Usage: remove <x> <y>" + Ansi.RESET);
        }

        try {
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            return new RemoveCommand(facade, new Position(x, y));
        } catch (NumberFormatException e) {
            return () -> System.out.println(Ansi.RED + "Invalid coordinates. Usage: remove <x> <y>" + Ansi.RESET);
        }
    }

    @Override
    public void execute() {
        EditResult result = facade.remove(pos); // ✅ guard phase dans GameFacade
        String color = result.success ? Ansi.GREEN : Ansi.RED;
        System.out.println(color + result.message + Ansi.RESET);
    }

    @Override
    public boolean isMutating() {
        return true;
    }
}
