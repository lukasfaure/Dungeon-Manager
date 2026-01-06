package fr.communautedelanneau.dungeon.core.model.tile;
import fr.communautedelanneau.dungeon.core.model.visitor.TileVisitor;

public class EntryTile implements Tile {

    private final int cost;

    public EntryTile(int cost) {
        this.cost = cost;
    }


    @Override
    public String type() {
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

    @Override
    public void accept(TileVisitor visitor) {
        visitor.visitTile(this);
    }
}
