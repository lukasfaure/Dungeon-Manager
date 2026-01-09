package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ShowCommandTest {

    private final GameFacade facade = new GameFacade();

    @Test
    void isNotMutating() {
        assertFalse(new ShowCommand(facade).isMutating());
    }

    @Test
    void execute_smokeTest_doesNotThrow() {
        assertDoesNotThrow(() -> new ShowCommand(facade).execute());
    }
}
