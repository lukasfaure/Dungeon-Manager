package fr.communautedelanneau.dungeon.tui.commands;

public class HelpCommand implements Command {

    @Override
    public void execute() {
        System.out.println("""
                Commands:
                  addmonster <kind> <x> <y>
                  help
                  game_remove <game_id>
                  load <game_id>
                  n 
                  place <floor|wall|trap|entry|treasure> <x> <y>
                  quit
                  remove <x> <y>
                  resize <up|down>
                  save <game_id>
                  score
                  show
                  start 
                """);
    }
}