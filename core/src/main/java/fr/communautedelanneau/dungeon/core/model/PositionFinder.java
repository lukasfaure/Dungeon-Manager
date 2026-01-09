package fr.communautedelanneau.dungeon.core.model;

/**
 * Utilitaires pour rechercher la position d'occupants dans la grille.
 * Permet de centraliser la logique au lieu de dupliquer des boucles (x, y)
 * dans plusieurs managers.
 */
public final class PositionFinder {

    private PositionFinder() {
        // utilitaire statique
    }

    public static Position findHeroPosition(Dungeon dungeon, Occupant hero) {
        Grid g = dungeon.grid();
        for (int y = 0; y < g.height(); y++) {
            for (int x = 0; x < g.width(); x++) {
                Position p = new Position(x, y);
                if (g.cellAt(p).getOccupant() == hero) {
                    return p;
                }
            }
        }
        return null;
    }
}

