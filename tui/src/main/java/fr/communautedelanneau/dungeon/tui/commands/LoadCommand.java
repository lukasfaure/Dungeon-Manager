package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class LoadCommand implements Command {

    private final GameFacade facade;
    private final String filename;

    // Constructeur privé
    private LoadCommand(GameFacade facade, String filename) {
        this.facade = facade;
        this.filename = filename;
    }

    @Override
    public void execute() {
        // 1. On gère l'erreur ici : si le nom est null, on affiche le message et on s'arrête.
        if (this.filename == null) {
            System.out.println(Ansi.RED + "Erreur : Précisez le nom de la sauvegarde (ex: load game1)" + Ansi.RESET);
            return;
        }

        // 2. Sinon, on charge normalement via la Facade
        var result = facade.loadGame(filename);
        String color = result.success ? Ansi.GREEN : Ansi.RED;
        System.out.println(color + result.message + Ansi.RESET);
    }

    @Override
    public boolean isMutating() {
        // Si filename est null, on n'a rien fait, donc false.
        // Sinon, on a chargé une partie, l'affichage change, donc true.
        return this.filename != null;
    }

    public static Command from(GameFacade facade, String[] parts) {
        // Si l'utilisateur n'a pas mis d'argument, on passe null au constructeur
        if (parts.length < 2) {
            return new LoadCommand(facade, null);
        }
        
        // Sinon on passe le nom du fichier
        return new LoadCommand(facade, parts[1]);
    }
}
