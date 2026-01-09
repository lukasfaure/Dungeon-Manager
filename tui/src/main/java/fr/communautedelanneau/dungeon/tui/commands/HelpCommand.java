package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class HelpCommand implements Command {

    @Override
    public void execute() {
        System.out.println(Ansi.CYAN + """
                Commands:
                  addmonster <kind> <x> <y>
                  strategy <name> (ou "strategy" pour lister)
                  save <game_id>
                  load <game_id>
                  game_remove <game_id>
                  load <game_id>
                  n 
                  place <floor|wall|trap|entry|treasure> <x> <y>
                  quit
                """ + Ansi.RESET);
    }
}
