package fr.communautedelanneau.dungeon.core.model.tile;

public class Traptile implements Tile {

    private final int cost;

    public TrapTile(int cost) {
        this.damage = damage;
    }

    public int damage() {
        return damage;
    }

    @Override
    public TileType type() {
        return "WallTile";
    }

    @Override
    public boolean isWalkable() {
        return false;
    }
}
