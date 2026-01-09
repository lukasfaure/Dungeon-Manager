package fr.communautedelanneau.dungeon.tui.commands;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.tui.TuiController;

class QuitCommandTest {

    static class FakeTuiController extends TuiController {
        boolean stopped = false;

        @Override
        public void stop() {
            stopped = true;
        }
    }

    @Test
    void execute_printsBye_andStopsController() {
        FakeTuiController controller = new FakeTuiController();

        String out = TestConsole.captureStdout(() -> new QuitCommand(controller).execute());

        assertTrue(out.contains("Ténèbres soient, le donjon s'endort."));
        assertTrue(controller.stopped, "stop() should have been called");
    }
}
