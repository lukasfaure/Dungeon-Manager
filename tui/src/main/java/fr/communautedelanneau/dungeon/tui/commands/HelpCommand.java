package fr.communautedelanneau.dungeon.tui.commands;

public class HelpCommand implements Command {

    @Override
    public void execute() {
        System.out.println("""
                Commands:
                  help
                  show
                  place <floor|wall|trap> <x> <y>
                  remove <x> <y>
                  addmonster <x> <y>
                  quit
                """);
    }
}