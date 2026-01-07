package fr.communautedelanneau.dungeon.tui.commands;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ScoreCommandTest {

    private PrintStream originalOut;
    private ByteArrayOutputStream outContent;

    @BeforeEach
    void setUp() {
        originalOut = System.out;
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    void execute_doesNotThrow_andPrintsScoreHeader() {
        ScoreCommand cmd = new ScoreCommand();

        assertDoesNotThrow(cmd::execute);

        String output = outContent.toString();
        assertTrue(output.contains("SCORE"), "Doit afficher un header SCORE");
        assertTrue(output.toLowerCase().contains("score"), "Doit afficher le mot score");
    }

    @Test
    void isMutating_isFalse() {
        ScoreCommand cmd = new ScoreCommand();
        assertFalse(cmd.isMutating(), "ScoreCommand ne doit pas être mutating");
    }
}
