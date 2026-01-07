package fr.communautedelanneau.dungeon.tui.commands;

public interface Command {
    void execute();

    /**
     * Indique si la commande modifie l'état du jeu (édition).
     * Si true, l'UI peut re-render automatiquement après exécution.
     */
    default boolean isMutating() {
        return false;
    }
}