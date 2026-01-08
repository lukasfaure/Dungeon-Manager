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
import fr.communautedelanneau.dungeon.tui.commands.UnknownCommand;


import fr.communautedelanneau.dungeon.tui.commands.ScoreCommand;

import fr.communautedelanneau.dungeon.tui.commands.ResizeCommand;


public class CommandParser {

    private final TuiController controller;

    public CommandParser(TuiController controller) {
        this.controller = controller;
    }

    public void parseAndExecute(String input) {
        String trimmed = input == null ? "" : input.trim();
        if (trimmed.isEmpty()) return;

        String[] parts = trimmed.split("\\s+");
        String cmd = parts[0].toLowerCase();

        Command command = switch (cmd) {
            case "help" -> new HelpCommand();
            case "show" -> new ShowCommand();
            case "place" -> PlaceCommand.from(parts);
            case "remove" -> RemoveCommand.from(parts);
            case "start" -> new StartCommand();
            case "score" -> new ScoreCommand(); 
            case "n" -> new NextTurnCommand();
            case "resize" -> ResizeCommand.from(parts);
            case "addmonster" -> AddMonsterCommand.from(parts);
            case "save" -> SaveCommand.from(parts);
            case "load" -> LoadCommand.from(parts);
            case "game_remove" -> GameRemoveCommand.from(parts);
            case "quit", "exit" -> new QuitCommand(controller);
            default -> new UnknownCommand(cmd);
        };

        command.execute();

        // Auto-refresh après une commande qui modifie l'état
        if (command.isMutating()) {
            new ShowCommand().execute();
        }
    }
}