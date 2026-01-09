package fr.communautedelanneau.dungeon.tui.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.app.GameFacade;

class RemoveCommandTest {

    private final GameFacade facade = new GameFacade();

    @Test
    void from_wrongArity_returnsUsageCommand() {
        Command cmd = RemoveCommand.from(facade, new String[]{"remove", "1"}); // length != 3

        String out = TestConsole.captureStdout(cmd::execute);
        assertTrue(out.contains("Usage: remove <x> <y>"));
        assertFalse(cmd.isMutating());
    }

    @Test
    void from_invalidCoordinates_returnsErrorCommand() {
        Command cmd = RemoveCommand.from(facade, new String[]{"remove", "x", "2"});

        String out = TestConsole.captureStdout(cmd::execute);
        assertTrue(out.contains("Invalid coordinates"));
        assertTrue(out.contains("Usage: remove <x> <y>"));
        assertFalse(cmd.isMutating());
    }

    @Test
    void from_valid_returnsMutatingRemoveCommand() {
        Command cmd = RemoveCommand.from(facade, new String[]{"remove", "1", "2"});

        assertEquals("RemoveCommand", cmd.getClass().getSimpleName());
        assertTrue(cmd.isMutating());
    }
}
