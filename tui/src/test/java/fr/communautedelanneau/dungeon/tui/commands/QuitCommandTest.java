package fr.communautedelanneau.dungeon.tui.commands;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.tui.TuiController;

class QuitCommandTest {

    static class FakeTuiController extends TuiController {
        boolean stopped = false;

        FakeTuiController(GameFacade facade) {
            super(facade);
        }

        @Override
        public void stop() {
            stopped = true;
        }
    }

    @Test
    void execute_printsBye_andStopsController() {
        FakeTuiController controller = new FakeTuiController(new GameFacade());

        String out = TestConsole.captureStdout(() -> new QuitCommand(controller).execute());

        assertTrue(out.contains("Ténèbres soient, le donjon s'endort."));
        assertTrue(controller.stopped, "stop() should have been called");
    }
}
