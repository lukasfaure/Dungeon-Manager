package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.edit.EditResult;
import fr.communautedelanneau.dungeon.core.model.Position;

import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class RemoveCommand implements Command {

    private final Position pos;

    private RemoveCommand(Position pos) {
        this.pos = pos;
    }

    public static Command from(String[] parts) {
        if (parts.length != 3) {
            return () -> System.out.println(Ansi.BLUE+"Usage: remove <x> <y>"+Ansi.RESET);
        }

        try {
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            return new RemoveCommand(new Position(x, y));
        } catch (NumberFormatException e) {
            return () -> System.out.println(Ansi.RED+"Invalid coordinates. Usage: remove <x> <y>"+Ansi.RESET);
        }
    }

    @Override
    public void execute() {
        GameFacade facade = GameFacade.getInstance();
        EditResult result = facade.remove(pos); // ✅ guard phase dans GameFacade
        System.out.println(result.message);
    }

    @Override
    public boolean isMutating() {
        return true;
    }
}
