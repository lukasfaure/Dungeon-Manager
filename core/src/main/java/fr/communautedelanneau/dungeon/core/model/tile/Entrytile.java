package fr.communautedelanneau.dungeon.core.model.tile;

public class Traptile implements Tile {

    private final int cost;

    public TrapTile(int cost) {
        this.cost = cost;
    }


    @Override
    public TileType type() {
        return "EntryTile";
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
