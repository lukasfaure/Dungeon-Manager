package fr.communautedelanneau.dungeon.tui.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class AddMonsterCommandTest {

    @Test
    void from_wrongArity_returnsUsageCommand() {
        Command cmd = AddMonsterCommand.from(new String[]{"addmonster", "1"}); // length != 3

        String out = TestConsole.captureStdout(cmd::execute);
        assertTrue(out.contains("Usage: addmonster <type> <x> <y>"));
        assertFalse(cmd.isMutating());
    }

    @Test
    void from_invalidCoordinates_returnsErrorCommand() {
        Command cmd = AddMonsterCommand.from(new String[]{"addmonster", "goblin", "x", "2"});

        String out = TestConsole.captureStdout(cmd::execute);
        assertTrue(out.contains("Invalid coordinates"));
        assertTrue(out.contains("Usage: addmonster <type> <x> <y>"));
        assertFalse(cmd.isMutating());
    }

    @Test
    void from_valid_returnsMutatingAddMonsterCommand() {
        Command cmd = AddMonsterCommand.from(new String[]{"addmonster", "goblin", "3", "4"});

        assertEquals("AddMonsterCommand", cmd.getClass().getSimpleName());
        assertTrue(cmd.isMutating());
    }

    @Test
    void execute_validCommand_printsConfirmation() {
        Command cmd = AddMonsterCommand.from(new String[]{"addmonster", "urukhai", "3", "4"});

        String out = TestConsole.captureStdout(cmd::execute);
        assertTrue(out.contains("Monster added at (3, 4)."));
    }
}
