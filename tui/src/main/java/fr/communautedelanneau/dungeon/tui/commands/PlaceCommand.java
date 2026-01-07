package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.edit.EditResult;
import fr.communautedelanneau.dungeon.core.model.Position;

public class PlaceCommand implements Command {

    private final String tileId;
    private final Position pos;

    private PlaceCommand(String tileId, Position pos) {
        this.tileId = tileId;
        this.pos = pos;
    }

    public static Command from(String[] parts) {
        if (parts.length != 4) {
            return () -> System.out.println("Usage: place <floor|wall|trap|entry|treasure> <x> <y>");
        }

        String tileId = parts[1].toLowerCase();
        if (!tileId.equals("floor") && !tileId.equals("wall") && !tileId.equals("trap") && !tileId.equals("treasure") && !tileId.equals("entry")) {
            return () -> System.out.println("Unknown tile: " + parts[1] + " (expected: floor, wall, trap, entry, treasure)");
        }

        try {
            int x = Integer.parseInt(parts[2]);
            int y = Integer.parseInt(parts[3]);

            // Outil Debug
            //System.out.println("DEBUG PlaceCommand - ligne 29 : Voici x :" + x + " et voici y : " + y);
            
            return new PlaceCommand(tileId, new Position(x, y));
        } catch (NumberFormatException e) {
            return () -> System.out.println("Invalid coordinates. Usage: place <floor|wall|trap|entry|treasure> <x> <y>");
        }
    }

    @Override
    public void execute() {

        GameFacade facade = GameFacade.getInstance();
        EditResult result = facade.editor().place(tileId, pos);
        System.out.println(result.message);
    }

    @Override
    public boolean isMutating() {
        return true;
    }
}