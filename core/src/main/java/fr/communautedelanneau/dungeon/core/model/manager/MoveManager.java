package fr.communautedelanneau.dungeon.core.model.manager;

import fr.communautedelanneau.dungeon.core.factory.tile.DefaultTileCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.TileCreator;
import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;
import fr.communautedelanneau.dungeon.core.model.visitor.DamageVisitor;
import fr.communautedelanneau.dungeon.core.model.visitor.TileVisitor;

public class MoveManager {
    private final Dungeon dungeon;

    // Visitor appliqué quand un héros ENTRE sur une case
    private final TileVisitor onEnterVisitor;

    public MoveManager(Dungeon dungeon) {
        this.dungeon = dungeon;
        this.onEnterVisitor = new DamageVisitor(); 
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

        // Vérifier si la case est marchable et n'a pas déjà un Occupant
        if (!targetCell.getTile().isWalkable()) return false;
        if (targetCell.getOccupant() != null) return false;

        // Déplacement
        Cell currentCell = dungeon.grid().cellAt(currentPos);
        currentCell.setOccupant(null);
        targetCell.setOccupant(hero);

        //  Application des effets de la tile d'arrivée (Visitor)
        targetCell.getTile().accept(onEnterVisitor, targetCell);

        // Si un héros marche sur un trap, on le remplace par le sol car il disparait
        if (targetCell.getTile() instanceof TrapTile) {
            TileCreator floorCreator = new DefaultTileCreator();
            Tile floor = floorCreator.createFloor();

            targetCell.setTile(floor);
        }

        return true;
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