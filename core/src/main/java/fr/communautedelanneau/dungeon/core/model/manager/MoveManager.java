package fr.communautedelanneau.dungeon.core.model.manager;

import fr.communautedelanneau.dungeon.core.factory.tile.DefaultTileCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.TileCreator;
import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.PositionFinder;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.visitor.DamageVisitor;
import fr.communautedelanneau.dungeon.core.model.visitor.TileVisitor;

public class MoveManager {
    private final Dungeon dungeon;
    private final TileCreator tileCreator;

    // Visitor appliqué quand un héros ENTRE sur une case
    private final TileVisitor onEnterVisitor;

    public MoveManager(Dungeon dungeon) {
        this(dungeon, new DefaultTileCreator());
    }

    public MoveManager(Dungeon dungeon, TileCreator tileCreator) {
        this.dungeon = dungeon;
        this.onEnterVisitor = new DamageVisitor();
        this.tileCreator = tileCreator;
    }

    /**
     * Déplace le héros vers une nouvelle position relative
     * @param dx déplacement en x (+1, -1, 0)
     * @param dy déplacement en y (+1, -1, 0)
     * @return true si le mouvement a été effectué
     */
    public boolean moveHero(Hero hero, int dx, int dy) {
        Position currentPos = PositionFinder.findHeroPosition(dungeon, hero);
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

        // Si la tuile est consommable, la remplacer
        Tile currentTile = targetCell.getTile();
        if (currentTile.isConsumable()) {
            Tile replacement = currentTile.consume(tileCreator);
            if (replacement != null) {
                targetCell.setTile(replacement);
            }
        }

        return true;
    }

}
