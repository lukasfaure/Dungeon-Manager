package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class SaveCommand implements Command {

    private final GameFacade facade;
    private final String filename;

    private SaveCommand(GameFacade facade, String filename) {
        this.facade = facade;
        this.filename = filename;
    }

    @Override
    public void execute() {
        var result = facade.saveGame(filename);
        String color = result.success ? Ansi.GREEN : Ansi.RED;
        System.out.println(color + result.message + Ansi.RESET);
    }

    @Override
    public boolean isMutating() {
        return true;
    }

    public static Command from(GameFacade facade, String[] parts) {
        if (parts.length < 2) {
            return new Command() {
                @Override
                public void execute() {
                    System.out.println(Ansi.RED + "Erreur : Veuillez spécifier un nom de fichier (ex: save game1)" + Ansi.RESET);
                }

                @Override
                public boolean isMutating() {
                    return false;
                }
            };
        }

        return new SaveCommand(facade, parts[1]);
    }
}
