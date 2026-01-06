package fr.communautedelanneau.dungeon.core.model.tile;

public class FloorTile implements Tile {

    private final int cost;

    public FloorTile(int cost) {
        this.cost = cost;
    }

    @Override
    public TileType type() {
        return "FloorTile";
    }

    @Override
    public boolean isWalkable() {
        return true;
    }

    @Override
    public int cost() {
        return cost;
    }
}
