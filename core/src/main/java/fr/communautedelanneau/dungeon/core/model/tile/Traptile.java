package fr.communautedelanneau.dungeon.core.model.tile;

public class TrapTile implements Tile {

    private final int damage;
    private final int cost;

    public TrapTile(int damage, int cost) {
        this.damage = damage;
        this.cost = cost;
    }

    public int damage() {
        return damage;
    }

    @Override
    public TileType type() {
        return "TrapTile";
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
    public void accept(EffectVisitor visitor) {
        visitor.visit(this);
    }
}
