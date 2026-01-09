package fr.communautedelanneau.dungeon.tui.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.app.GameFacade;

class PlaceCommandTest {

    private final GameFacade facade = new GameFacade();

    @Test
    void from_wrongArity_returnsUsageCommand() {
        Command cmd = PlaceCommand.from(facade, new String[]{"place", "wall", "1"}); // length != 4

        String out = TestConsole.captureStdout(cmd::execute);
        assertTrue(out.contains("Usage: place <floor|wall|trap|entry|treasure> <x> <y>"));
        assertFalse(cmd.isMutating());
    }

    @Test
    void from_unknownTile_returnsErrorCommand() {
        Command cmd = PlaceCommand.from(facade, new String[]{"place", "lava", "1", "2"});

        String out = TestConsole.captureStdout(cmd::execute);
        assertTrue(out.contains("Unknown tile: lava"));
        assertTrue(out.contains("expected: floor, wall, trap"));
        assertFalse(cmd.isMutating());
    }

    @Test
    void from_invalidCoordinates_returnsErrorCommand() {
        Command cmd = PlaceCommand.from(facade, new String[]{"place", "wall", "a", "2"});

        String out = TestConsole.captureStdout(cmd::execute);
        assertTrue(out.contains("Invalid coordinates"));
        assertTrue(out.contains("Usage: place <floor|wall|trap|entry|treasure> <x> <y>"));
        assertFalse(cmd.isMutating());
    }

    @Test
    void from_valid_returnsMutatingPlaceCommand() {
        Command cmd = PlaceCommand.from(facade, new String[]{"place", "wall", "1", "2"});

        assertEquals("PlaceCommand", cmd.getClass().getSimpleName());
        assertTrue(cmd.isMutating());
    }
}
