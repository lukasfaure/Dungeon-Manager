package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class GameRemoveCommand implements Command {

    private final GameFacade facade;
    private final String saveName;

    public GameRemoveCommand(GameFacade facade, String saveName) {
        this.facade = facade;
        this.saveName = saveName;
    }

    @Override
    public void execute() {
        if (saveName == null || saveName.isBlank()) {
            System.out.println(Ansi.RED + "Usage: game_remove <game_id>" + Ansi.RESET);
            return;
        }
        // Appel à la façade
        var result = facade.deleteGame(saveName);
        String color = result.success ? Ansi.GREEN : Ansi.RED;
        System.out.println(color + result.message + Ansi.RESET);
    }

    @Override
    public boolean isMutating() {
        return false; // Supprimer un fichier ne change pas l'affichage du jeu en cours
    }

    public static Command from(GameFacade facade, String[] parts) {
        // Si pas d'argument, on passe null
        if (parts.length < 2) {
            return new GameRemoveCommand(facade, null);
        }
        // Sinon on passe le nom
        return new GameRemoveCommand(facade, parts[1]);
    }
}
