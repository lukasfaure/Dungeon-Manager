package fr.communautedelanneau.dungeon.tui.commands;

public class HelpCommand implements Command {

    @Override
    public void execute() {
        System.out.println("""
                Commands:
                  help
                  show
                  place <floor|wall|trap|entry|treasure> <x> <y>
                  score
                  resize <up|down>
                  start (lance la vague)
                  n (prochain tour)
                  remove <x> <y>
                  addmonster <kind> <x> <y>
                  save <game_id>
                  load <game_id>
                  game_remove <game_id>
                  quit
                """);
    }
}