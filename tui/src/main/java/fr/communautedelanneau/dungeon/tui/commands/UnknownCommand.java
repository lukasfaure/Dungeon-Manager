package fr.communautedelanneau.dungeon.tui.commands;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class UnknownCommand implements Command {

    private final String cmd;

    public UnknownCommand(String cmd) {
        this.cmd = cmd;
    }

    @Override
    public void execute() {
        System.out.println(Ansi.RED + "Unknown command: " + cmd + " (type 'help')." + Ansi.RESET);
    }
}
