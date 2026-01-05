package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.tui.TuiController;

public class QuitCommand implements Command {

    private final TuiController controller;

    public QuitCommand(TuiController controller) {
        this.controller = controller;
    }

    @Override
    public void execute() {
        System.out.println("Bye.");
        controller.stop();
    }
}