package fr.communautedelanneau.dungeon.core.model.tile;
import fr.communautedelanneau.dungeon.core.model.visitor.TileVisitor;

import java.util.List;

import fr.communautedelanneau.dungeon.core.model.effect.Effect;

public class TrapTile implements Tile {

    private final int damage;
    private final int cost;
    private final List<Effect> effects;

    public TrapTile(int damage, int cost, List<Effect> effects) {
        this.damage = damage;
        this.cost = cost;
        this.effects = effects;
    }

    public int damage() {
        return damage;
    }

    public List<Effect> effects() {
        return effects;
    }

    @Override
    public String type() {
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
    public void accept(TileVisitor visitor) {
        visitor.visitTile(this);
    }
}
