package fr.communautedelanneau.dungeon.tui.commands;

public class UnknownCommand implements Command {

    private final String cmd;

    public UnknownCommand(String cmd) {
        this.cmd = cmd;
    }

    @Override
    public void execute() {
        System.out.println("Unknown command: " + cmd + " (type 'help').");
    }
}