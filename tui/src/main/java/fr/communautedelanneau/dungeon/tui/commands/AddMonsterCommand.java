package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.edit.EditResult;
import fr.communautedelanneau.dungeon.core.model.Position;

public class AddMonsterCommand implements Command {

    private final Position pos;

    private AddMonsterCommand(Position pos) {
        this.pos = pos;
    }

    public static Command from(String[] parts) {
        if (parts.length != 3) {
            return () -> System.out.println("Usage: addmonster <x> <y>");
        }

        try {
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            return new AddMonsterCommand(new Position(x, y));
        } catch (NumberFormatException e) {
            return () -> System.out.println("Invalid coordinates. Usage: addmonster <x> <y>");
        }
    }

    @Override
    public void execute() {
        GameFacade facade = GameFacade.getInstance();
        EditResult result = facade.editor().placeMonster(pos);
        System.out.println(result.message);
        System.out.println("Monster added at (" + pos.x() + ", " + pos.y() + ").");
    }
    @Override
    public boolean isMutating() {
        return true;
    }
}