package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.tui.TuiController;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class QuitCommand implements Command {

    private final TuiController controller;

    public QuitCommand(TuiController controller) {
        this.controller = controller;
    }

    @Override
    public void execute() {
        System.out.println(Ansi.YELLOW + "Bye." + Ansi.RESET);
        controller.stop();
    }
}
