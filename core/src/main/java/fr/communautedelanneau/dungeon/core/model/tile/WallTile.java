package fr.communautedelanneau.dungeon.core.model.tile;
import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.visitor.TileVisitor;

public class WallTile implements Tile {

    private final int cost;

    public WallTile(int cost) {
        this.cost = cost;
    }

    @Override
    public String type() {
        return "WallTile";
    }

    @Override
    public boolean isWalkable() {
        return false;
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
