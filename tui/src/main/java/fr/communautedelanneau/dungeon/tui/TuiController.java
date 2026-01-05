package fr.communautedelanneau.dungeon.tui;

import java.util.Scanner;

public class TuiController {

    private final Scanner scanner;
    private final CommandParser parser;
    private boolean running;

    public TuiController() {
        this.scanner = new Scanner(System.in);
        this.parser = new CommandParser(this);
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
                System.out.println("Error: " + ex.getMessage());
            } catch (Exception ex) {
                // On évite de crasher le TUI sur une erreur inattendue
                System.out.println("Unexpected error: " + ex.getClass().getSimpleName() + " - " + ex.getMessage());
            }
        }

        System.out.println("TUI stopped.");
    }

    public void stop() {
        this.running = false;
    }

    private void printWelcome() {
        System.out.println("Dungeon Manager — TUI");
        System.out.println("Type 'help' to list commands.");
        System.out.println();
        // On affiche une première fois l'état 
        parser.parseAndExecute("show");
    }
}