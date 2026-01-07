package fr.communautedelanneau.dungeon.tui.commands;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShowCommandTest {

    @Test
    void isNotMutating() {
        assertFalse(new ShowCommand().isMutating());
    }

    @Test
    void execute_smokeTest_doesNotThrow() {
        assertDoesNotThrow(() -> new ShowCommand().execute());
    }
}
