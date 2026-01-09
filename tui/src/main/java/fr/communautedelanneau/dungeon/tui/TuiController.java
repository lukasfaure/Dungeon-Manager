package fr.communautedelanneau.dungeon.tui;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

import java.util.Scanner;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class TuiController {

    private final Scanner scanner;
    private final CommandParser parser;
    private boolean running;

    public TuiController(GameFacade facade) {
        this.scanner = new Scanner(System.in);
        this.parser = new CommandParser(this, facade);
        this.running = true;
    }

    public void run() {
        printWelcome();

        while (running) {
            System.out.print("> ");
            String input;
            try {
                input = scanner.nextLine();
            } catch (Exception e) {
                // EOF / stream fermé
                break;
            }

            // Permet d'ignorer les lignes vides
            if (input == null || input.trim().isEmpty()) {
                continue;
            }

            try {
                parser.parseAndExecute(input);
            } catch (IllegalArgumentException ex) {
                System.out.println(Ansi.RED + "Error: " + ex.getMessage() + Ansi.RESET);
            } catch (Exception ex) {
                // On évite de crasher le TUI sur une erreur inattendue
                System.out.println(Ansi.RED + "Unexpected error: " + ex.getClass().getSimpleName() + " - " + ex.getMessage() + Ansi.RESET);
            }
        }

        System.out.println(Ansi.YELLOW + "TUI stopped." + Ansi.RESET);
    }

    public void stop() {
        this.running = false;
    }

    private void printWelcome() {
        System.out.println(Ansi.YELLOW + "« Un nouveau Maître s'éveille en Terre du Milieu. »" + Ansi.RESET);
        System.out.println("Dungeon Manager — TUI");
        System.out.println("Type '" + Ansi.CYAN + "help" + Ansi.RESET + "' to list commands.");
        System.out.println();
        // On affiche une première fois l'état 
        parser.parseAndExecute("show");
    }
}
