package fr.communautedelanneau.dungeon.tui.commands;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class HelpCommandTest {

    @Test
    void execute_printsHelp() {
        String out = TestConsole.captureStdout(() -> new HelpCommand().execute());

        assertTrue(out.contains("Commands:"), "Should print header");
        assertTrue(out.contains("help"), "Should list help");
        assertTrue(out.contains("show"), "Should list show");
        assertTrue(out.contains("place <floor|wall|trap|entry|treasure> <x> <y>"), "Should list place usage");
        assertTrue(out.contains("remove <x> <y>"), "Should list remove usage");
        assertTrue(out.contains("addmonster <kind> <x> <y>"), "Should list addmonster usage");
        assertTrue(out.contains("quit"), "Should list quit");
    }
}
