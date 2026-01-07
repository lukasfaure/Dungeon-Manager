package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.edit.EditResult;
import fr.communautedelanneau.dungeon.core.model.Position;

public class AddMonsterCommand implements Command {

    private final String monsterType;
    private final Position pos;

    private AddMonsterCommand(Position pos, String monsterType) {
        this.pos = pos;
        this.monsterType = monsterType;
    }

    public static Command from(String[] parts) {
        if (parts.length != 4) {
            return () -> System.out.println("Usage: addmonster <type> <x> <y>");
        }

        String monsterType = parts[1].toLowerCase();
        if (!monsterType.equals("goblin") && !monsterType.equals("nazgul") && !monsterType.equals("urukhai")) {
            return () -> System.out.println("Unknown tile: " + monsterType + " (expected: goblin, nazgul, urukhai)");
        }

        try {
            int x = Integer.parseInt(parts[2]);
            int y = Integer.parseInt(parts[3]);
            return new AddMonsterCommand(new Position(x, y), monsterType);
        } catch (NumberFormatException e) {
            return () -> System.out.println("Invalid coordinates. Usage: addmonster <type> <x> <y>");
        }
    }

    @Override
    public void execute() {
        GameFacade facade = GameFacade.getInstance();
        EditResult result = facade.editor().placeMonster(pos, monsterType);
        System.out.println(result.message);
        System.out.println("Monster added at (" + pos.x() + ", " + pos.y() + ").");
    }
    @Override
    public boolean isMutating() {
        return true;
    }
}