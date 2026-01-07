package fr.communautedelanneau.dungeon.tui.commands;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class UnknownCommandTest {

    @Test
    void execute_printsUnknownCommandMessage() {
        String out = TestConsole.captureStdout(() -> new UnknownCommand("plce").execute());

        assertTrue(out.contains("Unknown command: plce"));
        assertTrue(out.contains("type 'help'"));
    }
}
