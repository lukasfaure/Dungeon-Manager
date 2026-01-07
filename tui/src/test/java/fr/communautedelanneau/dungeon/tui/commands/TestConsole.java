package fr.communautedelanneau.dungeon.tui.commands;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

final class TestConsole {
    private TestConsole() {}

    static String captureStdout(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            action.run();
            return buffer.toString();
        } finally {
            System.setOut(original);
        }
    }
}
