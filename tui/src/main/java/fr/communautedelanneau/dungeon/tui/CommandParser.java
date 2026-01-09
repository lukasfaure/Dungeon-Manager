package fr.communautedelanneau.dungeon.tui;

import fr.communautedelanneau.dungeon.tui.commands.AddMonsterCommand;
import fr.communautedelanneau.dungeon.tui.commands.Command;
import fr.communautedelanneau.dungeon.tui.commands.GameRemoveCommand;
import fr.communautedelanneau.dungeon.tui.commands.HelpCommand;
import fr.communautedelanneau.dungeon.tui.commands.LoadCommand;
import fr.communautedelanneau.dungeon.tui.commands.NextTurnCommand;
import fr.communautedelanneau.dungeon.tui.commands.PlaceCommand;
import fr.communautedelanneau.dungeon.tui.commands.QuitCommand;
import fr.communautedelanneau.dungeon.tui.commands.RemoveCommand;
import fr.communautedelanneau.dungeon.tui.commands.SaveCommand;
import fr.communautedelanneau.dungeon.tui.commands.ShowCommand;
import fr.communautedelanneau.dungeon.tui.commands.StartCommand;
import fr.communautedelanneau.dungeon.tui.commands.StrategyCommand;
import fr.communautedelanneau.dungeon.tui.commands.UnknownCommand;


import fr.communautedelanneau.dungeon.tui.commands.ScoreCommand;

import fr.communautedelanneau.dungeon.tui.commands.ResizeCommand;

import fr.communautedelanneau.dungeon.core.app.GameFacade;

public class CommandParser {

    private final TuiController controller;
    private final GameFacade facade;

    public CommandParser(TuiController controller, GameFacade facade) {
        this.controller = controller;
        this.facade = facade;
    }

    public void parseAndExecute(String input) {
        String trimmed = input == null ? "" : input.trim();
        if (trimmed.isEmpty()) return;

        String[] parts = trimmed.split("\\s+");
        String cmd = parts[0].toLowerCase();

        Command command = switch (cmd) {
            case "help" -> new HelpCommand();
            case "show" -> new ShowCommand(facade);
            case "place" -> PlaceCommand.from(facade, parts);
            case "remove" -> RemoveCommand.from(facade, parts);
            case "start" -> new StartCommand(facade);
            case "score" -> new ScoreCommand(facade); 
            case "n" -> new NextTurnCommand(facade);
            case "resize" -> ResizeCommand.from(facade, parts);
            case "addmonster" -> AddMonsterCommand.from(facade, parts);
            case "save" -> SaveCommand.from(facade, parts);
            case "load" -> LoadCommand.from(facade, parts);
            case "game_remove" -> GameRemoveCommand.from(facade, parts);
            case "strategy" -> StrategyCommand.from(facade, parts);
            case "quit", "exit" -> new QuitCommand(controller);
            default -> new UnknownCommand(cmd);
        };

        command.execute();

        // Auto-refresh après une commande qui modifie l'état
        if (command.isMutating()) {
            new ShowCommand(facade).execute();
        }
    }
}
