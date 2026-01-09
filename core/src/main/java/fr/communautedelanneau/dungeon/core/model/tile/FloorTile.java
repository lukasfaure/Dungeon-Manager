package fr.communautedelanneau.dungeon.core.model.tile;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.visitor.TileVisitor;

public class FloorTile implements Tile {

    private final int cost;

    public FloorTile() {
       this.cost = 0; 
    }

    @Override
    public String type() {
        return TileType.FLOOR.webId();
    }

    @Override
    public boolean isWalkable() {
        return true;
    }

    @Override
    public int cost() {
        return cost;
    }

    @Override
    public void accept(TileVisitor visitor, Cell cell) {
        visitor.visit(this, cell);
    }
}
