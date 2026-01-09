package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.edit.EditResult;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class AddMonsterCommand implements Command {

    private final GameFacade facade;
    private final String monsterType;
    private final Position pos;

    private AddMonsterCommand(GameFacade facade, Position pos, String monsterType) {
        this.facade = facade;
        this.pos = pos;
        this.monsterType = monsterType;
    }

    public static Command from(GameFacade facade, String[] parts) {
        if (parts.length != 4) {
            return () -> System.out.println(Ansi.BLUE + "Usage: addmonster <type> <x> <y>" + Ansi.RESET);
        }

        String monsterType = parts[1].toLowerCase();
        if (!monsterType.equals("goblin")
                && !monsterType.equals("nazgul")
                && !monsterType.equals("urukhai")) {
            return () -> System.out.println(
                    Ansi.RED + "Unknown monster: " + monsterType + " (expected: goblin, nazgul, urukhai)" + Ansi.RESET);
        }

        try {
            int x = Integer.parseInt(parts[2]);
            int y = Integer.parseInt(parts[3]);
            return new AddMonsterCommand(facade, new Position(x, y), monsterType);
        } catch (NumberFormatException e) {
            return () -> System.out.println(Ansi.RED + "Invalid coordinates. Usage: addmonster <type> <x> <y>" + Ansi.RESET);
        }
    }

    @Override
    public void execute() {
        EditResult result = facade.addMonster(pos, monsterType); // ✅ guard phase
        String color = result.success ? Ansi.GREEN : Ansi.RED;
        System.out.println(color + result.message + Ansi.RESET);
    }

    @Override
    public boolean isMutating() {
        return true;
    }
}
