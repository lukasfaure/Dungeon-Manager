package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class HelpCommand implements Command {

    @Override
    public void execute() {
        System.out.println(Ansi.CYAN + """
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
                  strategy <name> (ou "strategy" pour lister)
                  save <game_id>
                  load <game_id>
                  game_remove <game_id>
                  quit
                """ + Ansi.RESET);
    }
}
