package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;

public class GameRemoveCommand implements Command {

    private final String saveName;

    public GameRemoveCommand(String saveName) {
        this.saveName = saveName;
    }

    @Override
    public void execute() {
        // Appel à la façade (Singleton)
        GameFacade.getInstance().deleteGame(saveName);
    }

    @Override
    public boolean isMutating() {
        return false; // Supprimer un fichier ne change pas l'affichage du jeu en cours
    }

    public static Command from(String[] parts) {
        // Si pas d'argument, on passe null
        if (parts.length < 2) {
            return new GameRemoveCommand(null);
        }
        // Sinon on passe le nom
        return new GameRemoveCommand(parts[1]);
    }
}
