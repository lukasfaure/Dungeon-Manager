package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class SaveCommand implements Command {

    private final String filename;

    private SaveCommand(String filename) {
        this.filename = filename;
    }

    @Override
    public void execute() {
        GameFacade facade = GameFacade.getInstance();
        facade.saveGame(filename);
    }

    @Override
    public boolean isMutating() {
        return false;
    }

    public static Command from(String[] parts) {
        if (parts.length < 2) {
            return new Command() {
                @Override
                public void execute() {
                    System.out.println(Ansi.RED+"Erreur : Veuillez spécifier un nom de fichier (ex: save game1)"+Ansi.RESET);
                }

                @Override
                public boolean isMutating() {
                    return false;
                }
            };
        }

        return new SaveCommand(parts[1]);
    }
}