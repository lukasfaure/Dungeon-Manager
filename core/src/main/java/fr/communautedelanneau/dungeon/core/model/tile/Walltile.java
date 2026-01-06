package fr.communautedelanneau.dungeon.core.model.tile;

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
    public void accept(TileVisitor visitor) {
        visitor.visit(this);
    }
}
