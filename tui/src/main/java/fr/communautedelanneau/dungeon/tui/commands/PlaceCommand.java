package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.edit.EditResult;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class PlaceCommand implements Command {

    private final GameFacade facade;
    private final String tileId;
    private final Position pos;

    private PlaceCommand(GameFacade facade, String tileId, Position pos) {
        this.facade = facade;
        this.tileId = tileId;
        this.pos = pos;
    }

    public static Command from(GameFacade facade, String[] parts) {
        if (parts.length != 4) {
            return () -> System.out.println(Ansi.BLUE + "Usage: place <floor|wall|trap|entry|treasure> <x> <y>" + Ansi.RESET);
        }

        String tileId = parts[1].toLowerCase();
        if (!tileId.equals("floor") && !tileId.equals("wall") && !tileId.equals("trap")
                && !tileId.equals("treasure") && !tileId.equals("entry")) {
            return () -> System.out.println(Ansi.RED + "Unknown tile: " + parts[1]
                    + " (expected: floor, wall, trap, entry, treasure)" + Ansi.RESET);
        }

        try {
            int x = Integer.parseInt(parts[2]);
            int y = Integer.parseInt(parts[3]);
            return new PlaceCommand(facade, tileId, new Position(x, y));
        } catch (NumberFormatException e) {
            return () -> System.out.println(Ansi.RED
                    + "Invalid coordinates. Usage: place <floor|wall|trap|entry|treasure> <x> <y>" + Ansi.RESET);
        }
    }

    @Override
    public void execute() {
        EditResult result = facade.place(this.tileId, this.pos); // guard phase dans GameFacade
        String color = result.success ? Ansi.GREEN : Ansi.RED;
        System.out.println(color + result.message + Ansi.RESET);
    }

    @Override
    public boolean isMutating() {
        return true;
    }
}
