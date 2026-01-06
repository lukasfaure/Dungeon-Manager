package fr.communautedelanneau.dungeon.core.model;
import fr.communautedelanneau.dungeon.core.model.hero.*;

public class MoveManager {
    private final Dungeon dungeon;

    public MoveManager(Dungeon dungeon) {
        this.dungeon = dungeon;
    }

    /**
     * Déplace le héros vers une nouvelle position relative
     * @param dx déplacement en x (+1, -1, 0)
     * @param dy déplacement en y (+1, -1, 0)
     * @return true si le mouvement a été effectué
     */

    public boolean moveHero(Hero hero, int dx, int dy) {
        Position currentPos = findPositionOf(hero);
        if (currentPos == null) return false;

        Position targetPos = new Position(currentPos.x() + dx, currentPos.y() + dy);
        if (!dungeon.grid().isInside(targetPos)) return false;
        Cell targetCell = dungeon.grid().cellAt(targetPos);

        //Vérifier si la case est marchable et n'a pas déjà un Occupant
        // Les héros ne peuvent pas être deux sur la même case :
        if (targetCell.getTile().isWalkable() && targetCell.getOccupant() == null) {
            Cell currentCell = dungeon.grid().cellAt(currentPos);
            currentCell.setOccupant(null);
            targetCell.setOccupant(hero);
            //ajouter observer
            return true;
        }
        return false;
    }

    /**
     * Trouve la position du héros sur la grille
     */
    private Position findPositionOf(Hero hero) {
        for (int y = 0; y < dungeon.grid().height(); y++) {
            for (int x = 0; x < dungeon.grid().width(); x++) {
                Position p = new Position(x, y);
                if (dungeon.grid().cellAt(p).getOccupant() == hero) {
                    return p;
                }
            }
        }
        return null;
    }
}